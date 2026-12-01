package org.example;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KundeTest {

    @Test
    void getKundennummer() {
        Kunde kunde = new Kunde(1, "Max Mustermann");   // Kunde anlegen

        // Erwartet: die Kundennummer stimmt
        assertEquals(1, kunde.getKundennummer());
    }

    @Test
    void getName() {
        Kunde kunde = new Kunde(1, "Max Mustermann");   // Kunde anlegen

        // Erwartet: der Name stimmt
        assertEquals("Max Mustermann", kunde.getName());
    }

    @Test
    void getKonto() {
        Kunde kunde = new Kunde(1, "Max Mustermann");   // Kunde anlegen

        // Erwartet: der Kunde hat ein Konto
        assertNotNull(kunde.getKonto());

        // Erwartet: das Konto startet mit 100,00 EUR (10000)
        assertEquals(10000, kunde.getKonto().getKontostand());
    }

}