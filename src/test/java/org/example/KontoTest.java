package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KontoTest {

    @Test
    void konto() {
        Konto konto = new Konto(100);

        assertEquals(100, konto.getKontostand());
    }

    @Test
    void getKontostand() {
        Konto konto = new Konto(10000);   // Konto mit 100,00 EUR anlegen

        // Erwartet: der Kontostand entspricht dem Startguthaben
        assertEquals(10000, konto.getKontostand());
    }

    @Test
    void einzahlen() {
        Konto konto = new Konto(10000);   // Konto mit 100,00 EUR anlegen

        // Erwartet: einzahlen(0) wirft eine IllegalArgumentException
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> konto.einzahlen(0)
        );

        // Erwartet: die Meldung stimmt
        assertEquals("Betrag muss positiv sein!", e.getMessage());
    }

    @Test
    void einzahlen50() {
        Konto konto = new Konto(10000);

        konto.einzahlen(5000);

        assertEquals(15000, konto.getKontostand());
    }

    @Test
    void auszahlen() {
        Konto konto = new Konto(10000);   // Konto mit 100,00 EUR anlegen

        // Erwartet: auszahlen(0) wirft eine IllegalArgumentException
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> konto.auszahlen(0)
        );

        // Erwartet: die Meldung stimmt
        assertEquals("Betrag muss positiv sein!", e.getMessage());
    }

    @Test
    void auszahlen30() {
        Konto konto = new Konto(10000);

        konto.auszahlen(3000);

        assertEquals(7000, konto.getKontostand());
    }

    @Test
    void auszahlengenauenKontostand() {
        Konto konto = new Konto(10000);

        konto.auszahlen(10000);

        assertEquals(0, konto.getKontostand());
    }

    @Test
    void auszahlenEinCentMehr() {
        Konto konto = new Konto(10000);

        assertThrows(
                IllegalStateException.class,
                () -> konto.auszahlen(10001)
        );
        assertEquals(10000, konto.getKontostand());
    }

    @Test
        //ein negativer Kontostand darf angelegt werden
    void negativerKontostand() {
        Konto konto = new Konto(-5000);

        assertEquals(-5000, konto.getKontostand());
    }

}

