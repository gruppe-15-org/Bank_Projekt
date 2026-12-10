package org.example;

import org.example.KontoRepository.KontoInfo;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class Bank {
    private final KontoRepository repo;

    public Bank(KontoRepository repo) {
        this.repo = repo;
    }

    public KontoInfo getKontoInfo(int kontoID) throws SQLException {
        return repo.laden(kontoID).orElseThrow(() -> new IllegalArgumentException("Konto mit der ID " + kontoID + " existiert nicht."));
    }

    public BigDecimal einzahlen(int kontoID, BigDecimal betrag) throws SQLException, IllegalArgumentException, IllegalStateException {
        return repo.einzahlen(kontoID, betrag);
    }

    public BigDecimal auszahlen(int kontoID, BigDecimal betrag) throws SQLException, IllegalArgumentException, IllegalStateException {
        return repo.auszahlen(kontoID, betrag);
    }

    public BigDecimal ueberweisen(int senderID, int empfaengerKontonummer, BigDecimal betrag, String zweck) throws SQLException, IllegalArgumentException, IllegalStateException {
        String zielKontonummer = repo.laden(empfaengerKontonummer).orElseThrow(() -> new IllegalArgumentException("Konto mit der ID " + empfaengerKontonummer + " existiert nicht.")).kontonummer();
        return repo.ueberweisen(senderID, zielKontonummer, betrag, zweck);
    }
}
