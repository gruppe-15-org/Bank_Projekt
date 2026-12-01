package org.example;

import java.time.LocalDate;

public class Festgeldkonto extends Konto { // mit extends erbt die "Unterklasse" von der "Superklasse"

    private double zinssatz;          // jährlich, z. B. 0.04 = 4 %
    private LocalDate laufzeitEnde;   // bis dahin ist das Geld gesperrt

    // Konstruktor 1: alles wird von außen übergeben
    public Festgeldkonto(long anlagebetrag, double zinssatz, LocalDate laufzeitEnde) {
        super(anlagebetrag);
        this.zinssatz = zinssatz;
        this.laufzeitEnde = laufzeitEnde;
    }

    // Konstruktor 2: Zinssatz ist von der Bank fest vorgegeben, Laufzeit in Jahren
    public Festgeldkonto(long anlagebetrag, int laufzeitJahre) {
        this(anlagebetrag, 0.04, LocalDate.now().plusYears(laufzeitJahre));
    }

    public double getZinssatz() {
        return zinssatz;
    }

    public LocalDate getLaufzeitEnde() {
        return laufzeitEnde;
    }

    public long jahreszinsen() {
        return Math.round(kontostand * zinssatz);   // Ergebnis in Cent
    }


    @Override
    public void auszahlen(long betrag) {
        if (LocalDate.now().isBefore(laufzeitEnde)) {
            throw new IllegalStateException("Festgeld ist noch bis " + laufzeitEnde + " gesperrt.");
        }
        super.auszahlen(betrag); // restliche Prüfungen macht Konto
    }
}