package org.example.controller;

import org.example.Bank;
import org.example.KontoRepository;
import org.example.dto.AuszahlungRequest;
import org.example.dto.EinzahlungRequest;
import org.example.dto.LoginRequest;
import org.example.dto.Ueberweisung;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.SQLException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class BankController {

    private final Bank bank;

    // Spring übergibt dir hier einfach BEIDE Instanzen automatisch
    public BankController(Bank bank) {
        this.bank = bank;
    }

    @PostMapping("/anmelden")
    public ResponseEntity<?> anmelden(@RequestBody LoginRequest request) {
        try {
            KontoRepository.KontoInfo kontoInfo = bank.anmelden(request.getKontoID(), request.getPin());
            return ResponseEntity.ok(kontoInfo);
        } catch (SQLException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 1. DEIN BISHERIGER CODE (drin lassen, falls schon vorhanden)
    @GetMapping("/konten/{kontoID}")
    public ResponseEntity<?> kontoAnzeigen(@PathVariable int kontoID) {
        try {
            KontoRepository.KontoInfo kontoInfo = bank.getKontoInfo(kontoID);
            return ResponseEntity.ok(kontoInfo);
        } catch (SQLException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 2. DER NEUE / KORRIGIERTE CODE (ersetzt deine alte Überweisungs-Methode)
    @PostMapping("/ueberweisungen")
    public ResponseEntity<?> ueberweisungAusfuehren(@RequestBody Ueberweisung request) {
        try {
            BigDecimal neuerKontostand = bank.ueberweisen(
                    request.getSenderID(),
                    request.getEmpfaengerKontonummer(),
                    request.getBetrag(),
                    request.getZweck()
            );
            return ResponseEntity.ok(neuerKontostand);

        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body("Fehler bei der Überweisung: " + e.getMessage());
        }
    }

    @PostMapping("/einzahlen")
    public ResponseEntity<?> einzahlenAusfuehren(@RequestBody EinzahlungRequest request) {
        try {
            BigDecimal neuerKontostand = bank.einzahlen(
                    request.getKontoID(),
                    request.getBetrag()
            );
            return ResponseEntity.ok(neuerKontostand);
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body("Fehler bei der Einzahlung: " + e.getMessage());
        }
    }

    @PostMapping("/auszahlen")
    public ResponseEntity<?> auszahlenAusfuehren(@RequestBody AuszahlungRequest request) {
        try {
            BigDecimal neuerKontostand = bank.auszahlen(request.getKontoID(), request.getBetrag());
            return ResponseEntity.ok(neuerKontostand);
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body("Fehler bei der Auszahlung: " + e.getMessage());
        }
    }
}