package org.example;

public class Konto {
    protected long kontostand; // Kontostand in Cent: 100,00 EUR = 10000

    public Konto(long startKontostand) { // Konstruktor: legt den Startkontostand fest
        this.kontostand = startKontostand;
    }//Konstruktor

    public long getKontostand() { // gibt den aktuellen Kontostand zurück
        return kontostand;
    } //Getter

    public void einzahlen(long betrag) {
        if (betrag <= 0) {
            throw new IllegalArgumentException("Betrag muss positiv sein!"); //Wenn der einzuzahlende Betrag kleiner als 0 ist, dann wird ein Fehler angezeigt.
        }
        kontostand = kontostand + betrag;
    }

    public void auszahlen(long betrag) {
        if (betrag <= 0) {
            throw new IllegalArgumentException("Betrag muss positiv sein!"); //Wenn der auszuzahlende Betrag kleiner als 0 ist, dann wird ein Fehler angezeigt.
        }
        if (betrag > kontostand) {
            throw new IllegalStateException("Nicht genug Guthaben."); //Wenn der Betrag, der ausgezahlt werden soll größer ist als das vorhandene Guthaben, dann wird ein Fehler angezeigt.
        }
        kontostand = kontostand - betrag;
    }
}