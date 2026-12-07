package org.example;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    static void main() throws SQLException {
        // DatenbankConnection.getConnection();

        try (Connection conn = DatenbankConnection.getConnection()) {
            System.out.println("Connection successful");
            Bank.terminalausgabe();
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }

//        if (DatenbankConnection.getConnection() != null) {
//            System.out.println("Connection successful");
//            Bank.terminalausgabe(); //hiermit wird die Methode terminalausgabe der Bank-Klasse aufgerufen
//
//        } else {
//            System.out.println("Connection failed");
//        }
    }
}

