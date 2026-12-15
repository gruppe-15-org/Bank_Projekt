package org.example;

import org.example.KontoRepository.KontoInfo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class KontoRepositoryTest {

    private final KontoRepository repo = new KontoRepository();

    // --- Tests für KontoInfo-Logik ---

    @Test
    void kontoInfo_istFestgeld_erkenntFestgeldkontoKorrekt() {
        LocalDate eroeffnung = LocalDate.of(2026, 1, 15);
        KontoInfo festgeld = new KontoInfo(
                1, KontoRepository.ART_FESTGELD, "Festgeldkonto", "100001", "DE89370400440532013000",
                new BigDecimal("1000.00"), BigDecimal.ZERO, eroeffnung, "Max Mustermann"
        );
        KontoInfo girokonto = new KontoInfo(
                2, 1, "Girokonto", "100002", "DE89370400440532013001",
                new BigDecimal("500.00"), new BigDecimal("200.00"), eroeffnung, "Erika Musterfrau"
        );

        assertTrue(festgeld.istFestgeld());
        assertEquals(LocalDate.of(2027, 1, 15), festgeld.festgeldEnde());
        assertEquals(1, festgeld.getKontoID());

        assertFalse(girokonto.istFestgeld());
    }

    // --- Tests für Eingabevalidierungen vor dem Datenbankzugriff ---

    @Test
    void einzahlen_mitNullOderNegativemBetrag_wirftIllegalArgumentException() {
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class, () -> {
            repo.einzahlen(1, BigDecimal.ZERO);
        });
        assertEquals("Betrag muss positiv sein!", exNull.getMessage());

        IllegalArgumentException exNegativ = assertThrows(IllegalArgumentException.class, () -> {
            repo.einzahlen(1, new BigDecimal("-15.00"));
        });
        assertEquals("Betrag muss positiv sein!", exNegativ.getMessage());
    }

    @Test
    void einzahlen_mitZuGrossemBetrag_wirftIllegalArgumentException() {
        BigDecimal zuGross = new BigDecimal("10000000000000.00");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            repo.einzahlen(1, zuGross);
        });
        assertEquals("Betrag ist zu groß.", ex.getMessage());
    }

    @Test
    void auszahlen_mitUngueltigemBetrag_wirftIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            repo.auszahlen(1, BigDecimal.ZERO);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            repo.auszahlen(1, new BigDecimal("-5.00"));
        });
    }

    @Test
    void ueberweisen_mitZuLangemVerwendungszweck_wirftIllegalArgumentException() {
        String zuLangerZweck = "x".repeat(501);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            repo.ueberweisen(1, "100002", new BigDecimal("10.00"), zuLangerZweck);
        });
        assertEquals("Der Verwendungszweck darf höchstens 500 Zeichen lang sein.", ex.getMessage());
    }

    @Test
    void ueberweisen_mitNegativemBetrag_wirftIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            repo.ueberweisen(1, "100002", new BigDecimal("-10.00"), "Test");
        });
    }
}
