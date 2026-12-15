package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class DatenbankConnectionTest {

    @Test
    void close_wennKeinTunnelOffenIst_wirftKeineException() {
        assertDoesNotThrow(DatenbankConnection::close);
    }

    @Test
    void close_beiMehrfachemAufruf_bleibtStabil() {
        assertDoesNotThrow(() -> {
            DatenbankConnection.close();
            DatenbankConnection.close();
        });
    }
}
