package org.example;

import java.time.LocalDate;

public class Kunde {

    // private = nur die Klasse Kunde selbst darf direkt darauf zugreifen
    // final = der Wert wird nur einmal gesetzt und danach nie mehr geändert
    private final int kundennummer;
    private final String name;
    private final Konto konto;
    private final Festgeldkonto festgeldkonto;


    // Konstruktor: wird bei new Kunde(...) in Bank aufgerufen
    public Kunde(int kundennummer, String name) {
        this.kundennummer = kundennummer;
        this.name = name;
        this.konto = new Konto(10000);
        this.festgeldkonto = new Festgeldkonto(10000, 0.04, LocalDate.now().plusYears(1));
    }

    public int getKundennummer() {
        return kundennummer;
    }

    public String getName() {
        return name;
    }

    // gibt das Konto dieses Kunden zurück; Bank arbeitet damit direkt (einzahlen, auszahlen)
    public Konto getKonto() {
        return konto;
    }

    public Festgeldkonto getFestgeldkonto() {
        return festgeldkonto;
    }
}