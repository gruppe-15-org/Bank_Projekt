package org.example.dto;

import java.math.BigDecimal;

public class Ueberweisung {
    private int senderID;
    private String empfaengerKontonummer;
    private BigDecimal betrag;
    private String zweck;

    // Leerer Konstruktor für Spring/JSON
    public Ueberweisung() {
    }

    // Getter & Setter (in IntelliJ per Cmd+N / Alt+Einfg generieren)
    public int getSenderID() {
        return senderID;
    }

    public void setSenderID(int senderID) {
        this.senderID = senderID;
    }

    public String getEmpfaengerKontonummer() {
        return empfaengerKontonummer;
    }

    public void setEmpfaengerKontonummer(String empfaengerKontonummer) {
        this.empfaengerKontonummer = empfaengerKontonummer;
    }

    public BigDecimal getBetrag() {
        return betrag;
    }

    public void setBetrag(BigDecimal betrag) {
        this.betrag = betrag;
    }

    public String getZweck() {
        return zweck;
    }

    public void setZweck(String zweck) {
        this.zweck = zweck;
    }
}
