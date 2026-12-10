package org.example.dto;

import java.math.BigDecimal;

public class AuszahlungRequest {
    private int kontoID;
    private BigDecimal betrag;

    public int getKontoID() {
        return kontoID;
    }

    public void setKontoID(int kontoID) {
        this.kontoID = kontoID;
    }

    public BigDecimal getBetrag() {
        return betrag;
    }

    public void setBetrag(BigDecimal betrag) {
        this.betrag = betrag;
    }
}