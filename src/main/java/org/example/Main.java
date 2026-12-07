package org.example;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    static void main() {
        try (Connection conn = DatenbankConnection.getConnection()) {
            System.out.println("Connection successful");
            Bank.terminalausgabe();
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}

