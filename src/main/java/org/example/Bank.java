package org.example;

import org.example.KontoRepository.Buchung;
import org.example.KontoRepository.KontoInfo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.springframework.stereotype.Service;

@Service
public class Bank {

    private static final int MAX_LOGIN_VERSUCHE = 3;

    public static void terminalausgabe() {
        Scanner sc = new Scanner(System.in);
        KontoRepository repo = new KontoRepository();

        KontoInfo angemeldet = anmelden(sc, repo);
        if (angemeldet == null) {
            return;
        }
        final int kontoID = angemeldet.kontoID();

        boolean run = true;
        while (run) {
            try {
                // Frischer Stand aus der Datenbank (andere Terminals könnten das Konto zwischenzeitlich geändert haben)
                KontoInfo konto = repo.laden(kontoID)
                        .orElseThrow(() -> new IllegalStateException("Das Konto existiert nicht mehr."));

                System.out.println("€€€--Mini Bankterminal--€€€");
                System.out.println("Konto: " + konto.kontonummer() + " (" + konto.kontoart() + ")");
                System.out.println("1.) Guthaben anzeigen");
                System.out.println("2.) Einzahlen");
                System.out.println("3.) Auszahlen");
                System.out.println("4.) Zinsprognose");
                System.out.println("5.) Festgeldkonto anzeigen");
                System.out.println("6.) Überweisen");
                System.out.println("7.) Kontoauszug");
                System.out.println("0.) Beenden");
                System.out.println("Bitte wählen Sie eine Option");
                int auswahl = sc.nextInt();

                switch (auswahl) { // cases für jede der wählbaren Optionen
                    case 1 -> {
                        System.out.println("Ihr aktueller Kontostand beträgt " + eur(konto.saldo()));
                        System.out.println("Dispolimit: " + eur(konto.dispolimit()));
                        System.out.println("IBAN: " + konto.iban());
                    }
                    case 2 -> {
                        System.out.println("Wie viel Geld möchten Sie einzahlen?");
                        BigDecimal neu = repo.einzahlen(kontoID, liesBetrag(sc));
                        System.out.println("Ihr Kontostand beträgt nun: " + eur(neu));
                    }
                    case 3 -> {
                        System.out.println("Wie viel Geld möchten Sie auszahlen?");
                        BigDecimal neu = repo.auszahlen(kontoID, liesBetrag(sc));
                        System.out.println("Ihr Kontostand beträgt nun: " + eur(neu));
                    }
                    case 4 -> {
                        System.out.println("Der Zinssatz beträgt 4% p.a.");
                        System.out.println("Wie viele Jahre willst du dein Geld anlegen?");
                        int jahre = sc.nextInt();
                        BigDecimal prognose = konto.saldo();

                        for (int jahr = 1; jahr <= jahre; jahr++) {
                            prognose = prognose.multiply(new BigDecimal("1.04")).setScale(2, RoundingMode.HALF_UP); // auf ganze Cent runden
                            System.out.println(jahr + ". Jahr: " + eur(prognose));
                        }
                    }
                    case 5 -> {
                        if (!konto.istFestgeld()) {
                            System.out.println("Dieses Konto ist kein Festgeldkonto (" + konto.kontoart() + ").");
                        } else {
                            long cent = konto.saldo().movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
                            Festgeldkonto festgeld = new Festgeldkonto(cent, 0.04, konto.festgeldEnde());
                            System.out.println("Festgeldkonto");
                            System.out.println("Kontostand: " + festgeld.getKontostand() / 100.0 + "€");
                            System.out.printf("Zinssatz: %.2f%% p.a.%n", festgeld.getZinssatz() * 100);
                            System.out.println("Gesperrt bis: " + festgeld.getLaufzeitEnde());
                            System.out.println("Jahreszinsen: " + festgeld.jahreszinsen() / 100.0 + "€");
                        }
                    }
                    case 6 -> {
                        System.out.println("Kontonummer des Empfängers:");
                        String empfaengerNr = sc.next();
                        System.out.println("Wie viel Geld möchten Sie überweisen?");
                        BigDecimal betrag = liesBetrag(sc);
                        System.out.println("Verwendungszweck (leer lassen mit Enter):");
                        sc.nextLine(); // Rest der vorherigen Zeile verwerfen
                        String zweck = sc.nextLine();
                        BigDecimal neu = repo.ueberweisen(kontoID, empfaengerNr, betrag, zweck);
                        System.out.println("Überwiesen an " + empfaengerNr + ". Ihr Kontostand beträgt nun: " + eur(neu));
                    }
                    case 7 -> {
                        List<Buchung> buchungen = repo.kontoauszug(kontoID, 20);
                        if (buchungen.isEmpty()) {
                            System.out.println("Noch keine Buchungen vorhanden.");
                        }
                        for (Buchung b : buchungen) {
                            System.out.printf("%s  %-20s %12s  %s %s%n", b.datum(), b.typ(), eur(b.betrag()),
                                    b.gegenkonto() == null ? "" : b.gegenkonto(),
                                    b.verwendungszweck() == null ? "" : "(" + b.verwendungszweck() + ")");
                        }
                    }
                    case 0 -> {
                        System.out.println("Einen Schönen Tag noch! Ihre Bank!");
                        run = false;
                    }
                    default -> System.out.println("Ungültige Auswahl, bitte erneut versuchen.");
                }

                if (run) {
                    System.out.println();
                    System.out.println("Möchten Sie noch etwas anderes machen?");
                    System.out.println("1.) Zurück zum Menü");
                    System.out.println("2.) Programm beenden");
                    int weiter = sc.nextInt();
                    if (weiter == 2) {
                        System.out.println("Einen Schönen Tag noch! Ihre Bank!");
                        run = false;
                    }
                }
            } catch (InputMismatchException e) { // Wenn zum Beispiel ein String eingegeben wird.
                System.out.println("Ungültige Eingabe, bitte nur Zahlen eingeben!");
                sc.nextLine();
            } catch (IllegalArgumentException e) { // Ungültiger Betrag, unbekanntes Empfängerkonto ...
                System.out.println("Fehler: " + e.getMessage());
            } catch (IllegalStateException e) {  // Nicht genug Guthaben, Festgeld gesperrt ...
                System.out.println("Fehler: " + e.getMessage());
            } catch (SQLException e) { // Datenbank nicht erreichbar, Constraint verletzt ...
                System.out.println("Datenbankfehler: " + e.getMessage());
            }
        }
    }

    /** Login mit Kontonummer und PIN; nach 3 Fehlversuchen oder Eingabe von 0 wird abgebrochen. */
    private static KontoInfo anmelden(Scanner sc, KontoRepository repo) {
        for (int versuch = 1; versuch <= MAX_LOGIN_VERSUCHE; versuch++) {
            System.out.println("Bitte Kontonummer eingeben (0 = Abbrechen):");
            String kontonummer = sc.next();
            if (kontonummer.equals("0")) {
                System.out.println("Einen Schönen Tag noch! Ihre Bank!");
                return null;
            }
            System.out.println("Bitte PIN eingeben:");
            String pin = sc.next();
            try {
                Optional<KontoInfo> konto = repo.anmelden(kontonummer, pin);
                if (konto.isPresent()) {
                    System.out.println("Willkommen, " + konto.get().kundenname() + "!");
                    return konto.get();
                }
                System.out.println("Kontonummer oder PIN falsch (Versuch " + versuch + " von " + MAX_LOGIN_VERSUCHE + ").");
            } catch (SQLException e) {
                System.out.println("Datenbankfehler: " + e.getMessage());
                return null;
            }
        }
        System.out.println("Zu viele Fehlversuche. Das Programm wird beendet.");
        return null;
    }

    /** Liest einen Euro-Betrag ein; Komma und Punkt sind erlaubt (12,50 oder 12.50). */
    private static BigDecimal liesBetrag(Scanner sc) {
        String eingabe = sc.next().replace(',', '.');
        try {
            return new BigDecimal(eingabe);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ungültiger Betrag, bitte zum Beispiel 12,50 eingeben.");
        }
    }

    private static String eur(BigDecimal betrag) {
        return String.format("%.2f€", betrag);
    }

    public List<Konto> getKonten() {
        return null;
    }
}
