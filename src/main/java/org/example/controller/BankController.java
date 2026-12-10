package org.example.controller;

import org.example.Bank;
import org.example.Konto;
import org.example.KontoRepository;
import org.example.dto.AuszahlungRequest;
import org.example.dto.EinzahlungRequest;
import org.example.dto.Ueberweisung;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class BankController {

    private final Bank bank;
    private final KontoRepository repo;

    // Spring übergibt dir hier einfach BEIDE Instanzen automatisch
    public BankController(Bank bank, KontoRepository kontoRepository) {
        this.bank = bank;
        this.repo = kontoRepository;
    }

    // 1. DEIN BISHERIGER CODE (drin lassen, falls schon vorhanden)
    @GetMapping("/konten")
    public List<KontoRepository.KontoInfo> getAlleKonten() throws SQLException {
        return repo.alleLaden();
    }

    // 2. DER NEUE / KORRIGIERTE CODE (ersetzt deine alte Überweisungs-Methode)
    @PostMapping("/ueberweisungen")
    public ResponseEntity<?> ueberweisungAusfuehren(@RequestBody Ueberweisung request) {
        try {
            BigDecimal neuerKontostand = repo.ueberweisen(
                    request.getSenderID(),
                    request.getEmpfaengerKontonummer(),
                    request.getBetrag(),
                    request.getZweck()
            );
            return ResponseEntity.ok(neuerKontostand);

        } catch (SQLException e) {
            return ResponseEntity.badRequest().body("Fehler bei der Überweisung: " + e.getMessage());
        }
    }

    @PostMapping("/einzahlen")
    public ResponseEntity<?> einzahlenAusfuehren(@RequestBody EinzahlungRequest request) {
        try {
            BigDecimal neuerKontostand = repo.einzahlen(request.getKontoID(), request.getBetrag());
            return ResponseEntity.ok(neuerKontostand);
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body("Fehler bei der Einzahlung: " + e.getMessage());
        }
    }

    @PostMapping("/auszahlen")
    public ResponseEntity<?> auszahlenAusfuehren(@RequestBody AuszahlungRequest request) {
        try {
            BigDecimal neuerKontostand = repo.auszahlen(request.getKontoID(), request.getBetrag());
            return ResponseEntity.ok(neuerKontostand);
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body("Fehler bei der Auszahlung: " + e.getMessage());
        }
    }
}
