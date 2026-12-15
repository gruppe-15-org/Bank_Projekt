package org.example;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class DatenbankConnectionIntegrationTest {

    @AfterAll
    static void aufraeumen() {
        DatenbankConnection.close();
    }

    @Test
    void getConnection_bautVerbindungAufUndFuehrtAbfrageAus() throws SQLException {
        try (Connection conn = DatenbankConnection.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());

            try (PreparedStatement ps = conn.prepareStatement("SELECT 1");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
            }
        }
    }

    @Test
    void getConnection_beiZweitemAufruf_verwendetOffenenTunnelWeiter() throws SQLException {
        try (Connection ersteVerbindung = DatenbankConnection.getConnection();
             Connection zweiteVerbindung = DatenbankConnection.getConnection()) {

            assertNotNull(ersteVerbindung);
            assertNotNull(zweiteVerbindung);
            assertFalse(ersteVerbindung.isClosed());
            assertFalse(zweiteVerbindung.isClosed());
        }
    }

    @Test
    void close_schliesstTunnelUndErneuterAufrufBautNeueVerbindungAuf() throws SQLException {
        try (Connection vorClose = DatenbankConnection.getConnection()) {
            assertFalse(vorClose.isClosed());
        }

        DatenbankConnection.close();

        try (Connection nachClose = DatenbankConnection.getConnection()) {
            assertNotNull(nachClose);
            assertFalse(nachClose.isClosed());
        }
    }
}
