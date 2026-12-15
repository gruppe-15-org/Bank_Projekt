package org.example;

import org.example.KontoRepository.Buchung;
import org.example.KontoRepository.KontoInfo;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class KontoRepositoryIntegrationTest {

    private final KontoRepository repo = new KontoRepository();

    @AfterAll
    static void aufraeumen() {
        DatenbankConnection.close();
    }

    // --- 1. Lesen & Login ---

    @Test
    @Order(1)
    void laden_mitVorhandenerUndUnbekannterId_liefertKorrektesOptional() throws SQLException {
        Optional<KontoInfo> vorhanden = repo.laden(1);
        assertTrue(vorhanden.isPresent());
        assertEquals(1, vorhanden.get().kontoID());

        Optional<KontoInfo> unbekannt = repo.laden(99999);
        assertTrue(unbekannt.isEmpty());
    }

    @Test
    @Order(2)
    void alleLaden_liefertListeMitKonten() throws SQLException {
        List<KontoInfo> konten = repo.alleLaden();

        assertFalse(konten.isEmpty());
        assertTrue(konten.stream().anyMatch(k -> k.kontoID() == 1));
    }

    @Test
    @Order(3)
    void anmeldenUndAnmeldenMitId_mitFalscherPin_liefertEmpty() throws SQLException {
        KontoInfo konto1 = repo.laden(1).orElseThrow();

        assertTrue(repo.anmelden(konto1.kontonummer(), "falschePin999").isEmpty());
        assertTrue(repo.anmeldenMitId(1, "falschePin999").isEmpty());
        assertTrue(repo.anmeldenMitId(99999, "1234").isEmpty());
    }

    // --- 2. Einzahlen & Auszahlen ---

    @Test
    @Order(4)
    void einzahlen_erhoehtKontostandInDerDatenbank() throws SQLException {
        BigDecimal alterSaldo = repo.laden(1).orElseThrow().saldo();
        BigDecimal einzahlung = new BigDecimal("25.00");

        BigDecimal neuerSaldo = repo.einzahlen(1, einzahlung);

        assertEquals(0, alterSaldo.add(einzahlung).compareTo(neuerSaldo));
    }

    @Test
    @Order(5)
    void auszahlen_verringertKontostandInDerDatenbank() throws SQLException {
        BigDecimal alterSaldo = repo.laden(1).orElseThrow().saldo();
        BigDecimal auszahlung = new BigDecimal("10.00");

        BigDecimal neuerSaldo = repo.auszahlen(1, auszahlung);

        assertEquals(0, alterSaldo.subtract(auszahlung).compareTo(neuerSaldo));
    }

    @Test
    @Order(6)
    void auszahlen_ueberGuthabenUndDispo_wirftIllegalStateException() throws SQLException {
        KontoInfo konto1 = repo.laden(1).orElseThrow();
        BigDecimal zuViel = konto1.saldo().add(konto1.dispolimit()).add(new BigDecimal("100.00"));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            repo.auszahlen(1, zuViel);
        });
        assertEquals("Nicht genug Guthaben.", ex.getMessage());
    }

    // --- 3. Überweisen & Kontoauszug ---

    @Test
    @Order(7)
    void ueberweisen_buchtBetragZwischenZweiKontenUndBuchtZurueck() throws SQLException {
        KontoInfo konto1 = repo.laden(1).orElseThrow();
        KontoInfo konto2 = repo.laden(2).orElseThrow();
        BigDecimal betrag = new BigDecimal("15.00");

        // Von Konto 1 an Konto 2 überweisen
        BigDecimal neuerSaldo1 = repo.ueberweisen(1, konto2.kontonummer(), betrag, "Integrationstest");
        assertEquals(0, konto1.saldo().subtract(betrag).compareTo(neuerSaldo1));

        // Betrag wieder von Konto 2 zurück auf Konto 1 überweisen (Ursprungszustand wiederherstellen)
        repo.ueberweisen(2, konto1.kontonummer(), betrag, "Integrationstest Rueckbuchung");
        BigDecimal endSaldo1 = repo.laden(1).orElseThrow().saldo();
        assertEquals(0, konto1.saldo().compareTo(endSaldo1));
    }

    @Test
    @Order(8)
    void ueberweisen_anSichSelbstOderUnbekanntesKonto_wirftIllegalArgumentException() throws SQLException {
        KontoInfo konto1 = repo.laden(1).orElseThrow();

        IllegalArgumentException selbst = assertThrows(IllegalArgumentException.class, () -> {
            repo.ueberweisen(1, konto1.kontonummer(), new BigDecimal("5.00"), "Selbsttest");
        });
        assertEquals("Sie können sich nicht selbst Geld überweisen.", selbst.getMessage());

        IllegalArgumentException unbekannt = assertThrows(IllegalArgumentException.class, () -> {
            repo.ueberweisen(1, "UNGUELTIG_99999", new BigDecimal("5.00"), "Test");
        });
        assertEquals("Empfängerkonto unbekannt.", unbekannt.getMessage());
    }
}
