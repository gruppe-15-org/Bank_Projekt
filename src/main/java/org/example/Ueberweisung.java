package org.example;

public class Ueberweisung {

    //Attribute
    private final Konto von;      // Konto, von dem abgebucht wird
    private final Konto nach;     // Konto, auf das gebucht wird
    private final long betrag;    // Betrag in Cent

    //Konstruktor
    public Ueberweisung(Konto von, Konto nach, long betrag) {
        this.von = von;
        this.nach = nach;
        this.betrag = betrag;
    }

    //Methode (basiert auf einzahlen und auszahlen)
    public void ausfuehren() {
        von.auszahlen(betrag);
        nach.einzahlen(betrag);
    }
}