package org.example;

import jakarta.annotation.PreDestroy;

import java.sql.Connection;
import java.sql.SQLException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Main {

    static void main(String[] args) {
        // 1. Verbindung zur Datenbank prüfen, bevor der Webserver startet
        try (Connection conn = DatenbankConnection.getConnection()) {
            System.out.println("Verbindung zur Datenbank erfolgreich: " + conn.getCatalog());
        } catch (SQLException e) {
            System.err.println("Datenbank nicht erreichbar: " + e.getMessage());
            return;
        }

        // 2. Spring-Boot-Webserver starten
        SpringApplication.run(Main.class, args);
    }

    // 3. SSH-Tunnel erst schließen, wenn die Anwendung beendet wird
    @PreDestroy
    public void onShutdown() {
        DatenbankConnection.close();
    }
}
