package org.example.dto;

import java.math.BigDecimal;

public class Ueberweisung {
    private int senderID;
    private int empfaengerKontonummer;
    private BigDecimal betrag;
    private String zweck;
    private String pin;

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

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

    public int getEmpfaengerKontonummer() {
        return empfaengerKontonummer;
    }

    public void setEmpfaengerKontonummer(int empfaengerKontonummer) {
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
