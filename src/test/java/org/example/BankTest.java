package org.example;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BankTest {

    // Test-Attrappe (Stub) in reinem Java – ersetzt die Datenbank im Test
    static class FakeKontoRepository extends KontoRepository {
        int uebergebeneKontoID;
        BigDecimal uebergebenerBetrag;

        @Override
        public Optional<KontoInfo> anmeldenMitId(int kontoID, String pin) {
            return Optional.empty();
        }

        @Override
        public BigDecimal einzahlen(int kontoID, BigDecimal betrag) {
            if (betrag == null || betrag.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Betrag muss positiv sein!");
            }
            this.uebergebeneKontoID = kontoID;
            this.uebergebenerBetrag = betrag;
            return new BigDecimal("100.00").add(betrag);
        }
    }

    @Test
    void einzahlen_mitGueltigemBetrag_gibtNeuenSaldoZurueck() throws SQLException {
        // 1. Arrange
        FakeKontoRepository fakeRepo = new FakeKontoRepository();
        Bank bank = new Bank(fakeRepo);

        // 2. Act
        BigDecimal ergebnis = bank.einzahlen(1, new BigDecimal("50.00"));

        // 3. Assert
        assertEquals(new BigDecimal("150.00"), ergebnis);
        assertEquals(1, fakeRepo.uebergebeneKontoID);
        assertEquals(new BigDecimal("50.00"), fakeRepo.uebergebenerBetrag);
    }

    @Test
    void einzahlen_mitNegativemBetrag_wirftException() {
        // 1. Arrange
        FakeKontoRepository fakeRepo = new FakeKontoRepository();
        Bank bank = new Bank(fakeRepo);

        // 2. Act & 3. Assert
        assertThrows(IllegalArgumentException.class, () -> {
            bank.einzahlen(1, new BigDecimal("-20.00"));
        });
    }
}
