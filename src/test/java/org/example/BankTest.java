package org.example;

import org.example.KontoRepository.KontoInfo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BankTest {

    // Reine Java-Testattrappe (Stub) – simuliert das Repository ohne Datenbank
    static class FakeKontoRepository extends KontoRepository {
        String letzteZielKontonummer;
        String letzterZweck;

        @Override
        public Optional<KontoInfo> laden(int kontoID) {
            if (kontoID == 1) {
                return Optional.of(new KontoInfo(
                        1, 1, "Girokonto", "100001", "DE89370400440532013000",
                        new BigDecimal("100.00"), new BigDecimal("500.00"), LocalDate.now(), "Max Mustermann"
                ));
            }
            if (kontoID == 2) {
                return Optional.of(new KontoInfo(
                        2, 1, "Girokonto", "100002", "DE89370400440532013001",
                        new BigDecimal("200.00"), new BigDecimal("500.00"), LocalDate.now(), "Erika Musterfrau"
                ));
            }
            return Optional.empty();
        }

        @Override
        public BigDecimal einzahlen(int kontoID, BigDecimal betrag) {
            if (betrag == null || betrag.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Betrag muss positiv sein!");
            }
            return new BigDecimal("100.00").add(betrag);
        }

        @Override
        public BigDecimal auszahlen(int kontoID, BigDecimal betrag) {
            if (betrag == null || betrag.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Betrag muss positiv sein!");
            }
            if (betrag.compareTo(new BigDecimal("100.00")) > 0) {
                throw new IllegalStateException("Nicht genügend Guthaben!");
            }
            return new BigDecimal("100.00").subtract(betrag);
        }

        @Override
        public BigDecimal ueberweisen(int senderID, String zielKontonummer, BigDecimal betrag, String zweck) {
            this.letzteZielKontonummer = zielKontonummer;
            this.letzterZweck = zweck;
            return new BigDecimal("100.00").subtract(betrag);
        }
    }

    // --- Tests für getKontoInfo ---

    @Test
    void getKontoInfo_mitVorhandenerId_gibtKontoZurueck() throws SQLException {
        Bank bank = new Bank(new FakeKontoRepository());

        KontoInfo info = bank.getKontoInfo(1);

        assertEquals(1, info.kontoID());
        assertEquals("100001", info.kontonummer());
        assertEquals("Max Mustermann", info.kundenname());
    }

    @Test
    void getKontoInfo_mitUnbekannterId_wirftException() {
        Bank bank = new Bank(new FakeKontoRepository());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            bank.getKontoInfo(99);
        });

        assertEquals("Konto mit der ID 99 existiert nicht.", ex.getMessage());
    }

    // --- Tests für einzahlen ---

    @Test
    void einzahlen_mitGueltigemBetrag_gibtNeuenSaldoZurueck() throws SQLException {
        Bank bank = new Bank(new FakeKontoRepository());

        BigDecimal neuerSaldo = bank.einzahlen(1, new BigDecimal("50.00"));

        assertEquals(new BigDecimal("150.00"), neuerSaldo);
    }

    @Test
    void einzahlen_mitNegativemBetrag_wirftException() {
        Bank bank = new Bank(new FakeKontoRepository());

        assertThrows(IllegalArgumentException.class, () -> {
            bank.einzahlen(1, new BigDecimal("-20.00"));
        });
    }

    // --- Tests für auszahlen ---

    @Test
    void auszahlen_mitGueltigemBetrag_gibtNeuenSaldoZurueck() throws SQLException {
        Bank bank = new Bank(new FakeKontoRepository());

        BigDecimal neuerSaldo = bank.auszahlen(1, new BigDecimal("40.00"));

        assertEquals(new BigDecimal("60.00"), neuerSaldo);
    }

    @Test
    void auszahlen_beiZuWenigGuthaben_wirftException() {
        Bank bank = new Bank(new FakeKontoRepository());

        assertThrows(IllegalStateException.class, () -> {
            bank.auszahlen(1, new BigDecimal("500.00"));
        });
    }

    // --- Tests für ueberweisen ---

    @Test
    void ueberweisen_mitGueltigenDaten_ermitteltKontonummerUndUeberweist() throws SQLException {
        FakeKontoRepository fakeRepo = new FakeKontoRepository();
        Bank bank = new Bank(fakeRepo);

        BigDecimal neuerSaldo = bank.ueberweisen(1, 2, new BigDecimal("30.00"), "Miete");

        assertEquals(new BigDecimal("70.00"), neuerSaldo);
        assertEquals("100002", fakeRepo.letzteZielKontonummer);
        assertEquals("Miete", fakeRepo.letzterZweck);
    }

    @Test
    void ueberweisen_mitUnbekanntemEmpfaenger_wirftException() {
        Bank bank = new Bank(new FakeKontoRepository());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            bank.ueberweisen(1, 99, new BigDecimal("30.00"), "Miete");
        });

        assertEquals("Konto mit der ID 99 existiert nicht.", ex.getMessage());
    }
}
