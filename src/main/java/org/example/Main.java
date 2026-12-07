package org.example;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) throws SQLException {
        // Verbindung zur Datenbank prüfen (über SSH-Tunnel, wenn in der .env konfiguriert)
        try (Connection conn = DatenbankConnection.getConnection()) {
            System.out.println("Verbindung zur Datenbank erfolgreich: " + conn.getCatalog());
        } catch (SQLException e) {
            System.err.println("Datenbank nicht erreichbar: " + e.getMessage());
            return;
        }

        Bank.terminalausgabe(); //hiermit wird die Methode terminalausgabe der Bank-Klasse aufgerufen

        DatenbankConnection.close(); // SSH-Tunnel schließen
    }
}

