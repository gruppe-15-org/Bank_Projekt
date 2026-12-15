package org.example;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Alle Datenbankzugriffe des Bankterminals (Tabellen: tbl_konten, tbl_kunden, tbl_kontoarten,
 * tbl_transaktionen). Das Schema wird nicht verändert, nur gelesen und beschrieben.
 * <p>
 * Geldbeträge sind hier BigDecimal in Euro (DECIMAL(15,2) in der Datenbank).
 * Jede Buchung läuft in einer Transaktion: Konto sperren, prüfen, Saldo ändern, Buchung eintragen.
 */

@Repository
public class KontoRepository {

    // IDs aus tbl_transaktionsarten / tbl_kontoarten (siehe Data_Tables.sql)
    static final int TYP_EINZAHLUNG = 1;
    static final int TYP_AUSZAHLUNG = 2;
    static final int TYP_UEBERWEISUNG = 3;
    static final int TYP_ZINSGUTSCHRIFT = 7;
    static final int TYP_RUECKERSTATTUNG = 12;
    static final int ART_FESTGELD = 4;

    /**
     * Das Festgeld ist ab Kontoeröffnung so viele Jahre gesperrt (die DB hat dafür keine eigene Spalte).
     */
    static final int FESTGELD_LAUFZEIT_JAHRE = 1;

    private static final BigDecimal MAX_BETRAG = new BigDecimal("9999999999999.99");

    private static final String SELECT_KONTO = """
            SELECT k.kontoID, k.kontoartID, a.beschreibung AS kontoart, k.kontonummer, k.iban,
                   k.saldo, k.dispolimit, k.eroeffnung,
                   CONCAT(c.vorname, ' ', c.nachname) AS kunde
            FROM tbl_konten k
            JOIN tbl_kontoarten a ON a.kontoartID = k.kontoartID
            JOIN tbl_kunden c ON c.kundeID = k.kundeID
            """;

    /**
     * Ein Konto mit den Angaben, die das Terminal anzeigt.
     */
    public record KontoInfo(int kontoID, int kontoartID, String kontoart, String kontonummer, String iban,
                            BigDecimal saldo, BigDecimal dispolimit, LocalDate eroeffnung, String kundenname) {

        public boolean istFestgeld() {
            return kontoartID == ART_FESTGELD;
        }

        public LocalDate festgeldEnde() {
            return eroeffnung.plusYears(FESTGELD_LAUFZEIT_JAHRE);
        }

        public int getKontoID() {
            return kontoID;
        }
    }

    /**
     * Eine Zeile im Kontoauszug; betrag ist aus Sicht des Kontos (positiv = Eingang, negativ = Ausgang).
     */
    public record Buchung(LocalDate datum, String typ, BigDecimal betrag, String gegenkonto, String verwendungszweck) {
    }

    // ------------------------------------------------------------------ Lesen

    /**
     * Login: Kontonummer + PIN. Die PIN wird in der DB als SHA2(PIN + salt) verglichen.
     */
    public Optional<KontoInfo> anmelden(String kontonummer, String pin) throws SQLException {
        String sql = SELECT_KONTO
                + " WHERE k.kontonummer = ? AND k.aktiv = 'y' AND k.pin_hash = SHA2(CONCAT(?, k.salt), 256)";
        try (Connection con = DatenbankConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kontonummer);
            ps.setString(2, pin);
            return liesKonto(ps);
        }
    }

    /**
     * Lädt ein Konto frisch aus der DB (z. B. für den aktuellen Saldo).
     */
    public Optional<KontoInfo> laden(int kontoID) throws SQLException {
        try (Connection con = DatenbankConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_KONTO + " WHERE k.kontoID = ?")) {
            ps.setInt(1, kontoID);
            return liesKonto(ps);
        }
    }

    /**
     * Die letzten Buchungen des Kontos, neueste zuerst.
     */
    public List<Buchung> kontoauszug(int kontoID, int anzahl) throws SQLException {
        String sql = """
                SELECT t.datum, t.typID, a.beschreibung AS typ, t.senderKontoID, t.empfaengerKontoID,
                       t.betrag, t.verwendungszweck, s.kontonummer AS senderNr, e.kontonummer AS empfaengerNr
                FROM tbl_transaktionen t
                JOIN tbl_transaktionsarten a ON a.typID = t.typID
                JOIN tbl_konten s ON s.kontoID = t.senderKontoID
                LEFT JOIN tbl_konten e ON e.kontoID = t.empfaengerKontoID
                WHERE t.senderKontoID = ? OR t.empfaengerKontoID = ?
                ORDER BY t.datum DESC, t.transaktionsID DESC
                LIMIT ?
                """;
        List<Buchung> buchungen = new ArrayList<>();
        try (Connection con = DatenbankConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, kontoID);
            ps.setInt(2, kontoID);
            ps.setInt(3, anzahl);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int typID = rs.getInt("typID");
                    boolean empfaenger = rs.getInt("empfaengerKontoID") == kontoID && !rs.wasNull();
                    // Eingang: Überweisung an uns, oder alleinstehende Gutschrift (Einzahlung, Zinsen, Rückerstattung)
                    boolean eingang = empfaenger || typID == TYP_EINZAHLUNG || typID == TYP_ZINSGUTSCHRIFT || typID == TYP_RUECKERSTATTUNG;
                    BigDecimal betrag = eingang ? rs.getBigDecimal("betrag") : rs.getBigDecimal("betrag").negate();
                    String gegenkonto = empfaenger ? rs.getString("senderNr") : rs.getString("empfaengerNr");
                    buchungen.add(new Buchung(rs.getDate("datum").toLocalDate(), rs.getString("typ"), betrag, gegenkonto, rs.getString("verwendungszweck")));
                }
            }
        }
        return buchungen;
    }

    // ---------------------------------------------------------------- Buchen

    public Optional<KontoInfo> anmeldenMitId(int kontoID, String pin) throws SQLException {
        String sql = SELECT_KONTO
                + " WHERE k.kontoID = ? AND k.aktiv = 'y' AND k.pin_hash = SHA2(CONCAT(?, k.salt), 256)";
        try (Connection con = DatenbankConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, kontoID);
            ps.setString(2, pin);
            return liesKonto(ps);
        }
    }


    /**
     * Zahlt ein und gibt den neuen Saldo zurück.
     */
    public BigDecimal einzahlen(int kontoID, BigDecimal betrag) throws SQLException {
        BigDecimal b = pruefeBetrag(betrag);
        return inTransaktion(con -> {
            Zeile z = sperre(con, kontoID);
            pruefeAktiv(z, "Das Konto");
            BigDecimal neu = z.saldo().add(b);
            setzeSaldo(con, kontoID, neu);
            buche(con, kontoID, null, TYP_EINZAHLUNG, b, "Einzahlung am Terminal");
            return neu;
        });
    }

    /**
     * Zahlt aus (auch ins Dispo, solange das Dispolimit reicht) und gibt den neuen Saldo zurück.
     */
    public BigDecimal auszahlen(int kontoID, BigDecimal betrag) throws SQLException {
        BigDecimal b = pruefeBetrag(betrag);
        return inTransaktion(con -> {
            Zeile z = sperre(con, kontoID);
            pruefeAktiv(z, "Das Konto");
            pruefeAbbuchung(z, b);
            BigDecimal neu = z.saldo().subtract(b);
            setzeSaldo(con, kontoID, neu);
            buche(con, kontoID, null, TYP_AUSZAHLUNG, b, "Auszahlung am Terminal");
            return neu;
        });
    }

    /**
     * Überweist an die Kontonummer eines anderen Kontos und gibt den neuen Saldo des Senders zurück.
     */
    public BigDecimal ueberweisen(int senderID, String empfaengerKontonummer, BigDecimal betrag, String zweck)
            throws SQLException {
        BigDecimal b = pruefeBetrag(betrag);
        if (zweck != null && zweck.length() > 500) {
            throw new IllegalArgumentException("Der Verwendungszweck darf höchstens 500 Zeichen lang sein.");
        }
        return inTransaktion(con -> {
            int empfaengerID = findeKontoID(con, empfaengerKontonummer);
            if (empfaengerID == senderID) {
                throw new IllegalArgumentException("Sie können sich nicht selbst Geld überweisen.");
            }
            // Immer in gleicher Reihenfolge sperren (kleinere ID zuerst), damit sich zwei Überweisungen nicht blockieren
            Zeile sender;
            Zeile empfaenger;
            if (senderID < empfaengerID) {
                sender = sperre(con, senderID);
                empfaenger = sperre(con, empfaengerID);
            } else {
                empfaenger = sperre(con, empfaengerID);
                sender = sperre(con, senderID);
            }
            pruefeAktiv(sender, "Ihr Konto");
            pruefeAktiv(empfaenger, "Das Empfängerkonto");
            pruefeAbbuchung(sender, b);

            BigDecimal neuSender = sender.saldo().subtract(b);
            setzeSaldo(con, senderID, neuSender);
            setzeSaldo(con, empfaengerID, empfaenger.saldo().add(b));
            buche(con, senderID, empfaengerID, TYP_UEBERWEISUNG, b, zweck);
            return neuSender;
        });
    }

    // ------------------------------------------------------------- Hilfsmethoden

    /**
     * Die gesperrte Kontozeile, mit der die Prüfungen laufen.
     */
    private record Zeile(int kontoartID, BigDecimal saldo, BigDecimal dispolimit, boolean aktiv, LocalDate eroeffnung) {
    }

    @FunctionalInterface
    private interface Aktion<T> {
        T ausfuehren(Connection con) throws SQLException;
    }

    /**
     * Führt die Aktion in einer Datenbank-Transaktion aus: bei jedem Fehler wird alles zurückgerollt.
     */
    private <T> T inTransaktion(Aktion<T> aktion) throws SQLException {
        try (Connection con = DatenbankConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                T ergebnis = aktion.ausfuehren(con);
                con.commit();
                return ergebnis;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private Optional<KontoInfo> liesKonto(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return Optional.empty();
            }
            return Optional.of(new KontoInfo(
                    rs.getInt("kontoID"), rs.getInt("kontoartID"), rs.getString("kontoart"),
                    rs.getString("kontonummer"), rs.getString("iban"), rs.getBigDecimal("saldo"),
                    rs.getBigDecimal("dispolimit"), rs.getDate("eroeffnung").toLocalDate(), rs.getString("kunde")));
        }
    }

    /**
     * Sperrt die Kontozeile bis zum Ende der Transaktion und liest den aktuellen Stand.
     */
    private Zeile sperre(Connection con, int kontoID) throws SQLException {
        String sql = "SELECT kontoartID, saldo, dispolimit, aktiv, eroeffnung FROM tbl_konten WHERE kontoID = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, kontoID);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Konto existiert nicht.");
                }
                return new Zeile(rs.getInt("kontoartID"), rs.getBigDecimal("saldo"), rs.getBigDecimal("dispolimit"),
                        "y".equals(rs.getString("aktiv")), rs.getDate("eroeffnung").toLocalDate());
            }
        }
    }

    private int findeKontoID(Connection con, String kontonummer) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT kontoID FROM tbl_konten WHERE kontonummer = ?")) {
            ps.setString(1, kontonummer);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Empfängerkonto unbekannt.");
                }
                return rs.getInt("kontoID");
            }
        }
    }

    private void setzeSaldo(Connection con, int kontoID, BigDecimal saldo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE tbl_konten SET saldo = ? WHERE kontoID = ?")) {
            ps.setBigDecimal(1, saldo);
            ps.setInt(2, kontoID);
            ps.executeUpdate();
        }
    }

    /**
     * Trägt eine Buchung in tbl_transaktionen ein (empfaengerID = null bei Ein-/Auszahlung).
     */
    private void buche(Connection con, int senderID, Integer empfaengerID, int typID, BigDecimal betrag, String zweck)
            throws SQLException {
        // VALUES (senderID, empfaengerID, typID, betrag, zweck, CURDATE())
        String sql = """
                INSERT INTO tbl_transaktionen
                        (senderKontoID, empfaengerKontoID, typID, betrag, verwendungszweck, datum)
                VALUES
                        (?, ?, ?, ?, ?, CURDATE())
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, senderID);                       // senderKontoID
            if (empfaengerID == null) {
                ps.setNull(2, Types.INTEGER);             // empfaengerKontoID (NULL bei Ein-/Auszahlung)
            } else {
                ps.setInt(2, empfaengerID);
            }
            ps.setInt(3, typID);                          // typID
            ps.setBigDecimal(4, betrag);                  // betrag
            if (zweck == null || zweck.isBlank()) {
                ps.setNull(5, Types.VARCHAR);             // verwendungszweck
            } else {
                ps.setString(5, zweck.trim());
            }
            ps.executeUpdate();
        }
    }

    private static BigDecimal pruefeBetrag(BigDecimal betrag) {
        BigDecimal b = betrag.setScale(2, RoundingMode.HALF_UP);
        if (b.signum() <= 0) {
            throw new IllegalArgumentException("Betrag muss positiv sein!");
        }
        if (b.compareTo(MAX_BETRAG) > 0) {
            throw new IllegalArgumentException("Betrag ist zu groß.");
        }
        return b;
    }

    private static void pruefeAktiv(Zeile z, String wer) {
        if (!z.aktiv()) {
            throw new IllegalStateException(wer + " ist nicht aktiv.");
        }
    }

    /**
     * Prüft Festgeld-Sperre und Dispolimit für eine Abbuchung (die DB prüft das Dispolimit zusätzlich per CHECK).
     */
    private static void pruefeAbbuchung(Zeile z, BigDecimal betrag) {
        if (z.kontoartID() == ART_FESTGELD) {
            LocalDate ende = z.eroeffnung().plusYears(FESTGELD_LAUFZEIT_JAHRE);
            if (LocalDate.now().isBefore(ende)) {
                throw new IllegalStateException("Festgeld ist noch bis " + ende + " gesperrt.");
            }
        }
        if (z.saldo().subtract(betrag).compareTo(z.dispolimit().negate()) < 0) {
            throw new IllegalStateException("Nicht genug Guthaben.");
        }
    }

    public List<KontoInfo> alleLaden() throws SQLException {
        List<KontoInfo> konten = new ArrayList<>();
        String sql = SELECT_KONTO + " ORDER BY k.kontoID";

        try (Connection con = DatenbankConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                konten.add(mapKontoInfo(rs));
            }
        }
        return konten;
    }

    private KontoInfo mapKontoInfo(ResultSet rs) throws SQLException {
        return new KontoInfo(
                rs.getInt("kontoID"), rs.getInt("kontoartID"), rs.getString("kontoart"),
                rs.getString("kontonummer"), rs.getString("iban"), rs.getBigDecimal("saldo"),
                rs.getBigDecimal("dispolimit"), rs.getDate("eroeffnung").toLocalDate(), rs.getString("kunde")
        );
    }

    /**
     * Login & PIN-Prüfung über die kontoID.
     */
    public Optional<KontoInfo> anmeldenMitId(int kontoID, String pin) throws SQLException {
        String sql = SELECT_KONTO
                + " WHERE k.kontoID = ? AND k.aktiv = 'y' AND k.pin_hash = SHA2(CONCAT(?, k.salt), 256)";
        try (Connection con = DatenbankConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, kontoID);
            ps.setString(2, pin);
            return liesKonto(ps);
        }
    }


}