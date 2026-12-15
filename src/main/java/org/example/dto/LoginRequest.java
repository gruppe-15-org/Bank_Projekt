package org.example.dto;

public class LoginRequest {
    private int kontoID;
    private String pin;

    public int getKontoID() { return kontoID; }
    public void setKontoID(int kontoID) { this.kontoID = kontoID; }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
}
