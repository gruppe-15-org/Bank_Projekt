package org.example;

import java.sql.SQLException;

public class Main {

    static void main() throws SQLException {
        DatenbankConnection.getConnection();

        if (DatenbankConnection.getConnection() != null) {
            System.out.println("Connection successful");
        }

        Bank.terminalausgabe(); //hiermit wird die Methode terminalausgabe der Bank-Klasse aufgerufen

    }
}

