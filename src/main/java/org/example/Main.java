package org.example;

import java.sql.SQLException;

public class Main {

    static void main() throws SQLException {
        DatenbankConnection.getConnection();

        Bank.terminalausgabe(); //hiermit wird die Methode terminalausgabe der Bank-Klasse aufgerufen

    }
}

