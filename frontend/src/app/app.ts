import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatToolbarModule } from '@angular/material/toolbar';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatTabsModule } from '@angular/material/tabs';
import { MatIconModule } from '@angular/material/icon';

import { BankService } from './services/bank';
import { KontoInfo } from './models/bank.model';

type TransaktionsTyp = 'einzahlen' | 'auszahlen' | 'ueberweisen';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatToolbarModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatTabsModule,
    MatIconModule
  ],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  private bankService = inject(BankService);

  // Login-Felder
  ausgewaehlteKontoID: number | null = null;
  loginPin: string = '';

  // Zustand
  konto = signal<KontoInfo | null>(null);
  fehlerMeldung = signal<string>('');
  erfolgMeldung = signal<string>('');

  // PIN-Bestätigung vor Transaktionen
  offeneTransaktion = signal<TransaktionsTyp | null>(null);
  transaktionsPin: string = '';

  // Formularfelder
  buchungsBetrag: number | null = null;
  empfaengerID: number | null = null;
  ueberweisungBetrag: number | null = null;
  verwendungszweck: string = '';

  anmelden(): void {
    this.nachrichtenLeeren();
    if (!this.ausgewaehlteKontoID || !this.loginPin) {
      this.fehlerMeldung.set('Bitte Konto-ID und PIN eingeben.');
      return;
    }

    this.bankService.anmelden({
      kontoID: this.ausgewaehlteKontoID,
      pin: this.loginPin
    }).subscribe({
      next: (daten) => {
        this.konto.set(daten);
        this.loginPin = ''; // PIN aus Sicherheit direkt löschen
      },
      error: (err) => {
        this.konto.set(null);
        this.loginPin = '';
        this.fehlerMeldung.set(
          typeof err.error === 'string' ? err.error : 'Anmeldung fehlgeschlagen.'
        );
      }
    });
  }

  abmelden(): void {
    this.konto.set(null);
    this.ausgewaehlteKontoID = null;
    this.loginPin = '';
    this.transaktionsPin = '';
    this.offeneTransaktion.set(null);
    this.buchungsBetrag = null;
    this.empfaengerID = null;
    this.ueberweisungBetrag = null;
    this.verwendungszweck = '';
    this.nachrichtenLeeren();
  }

  // Öffnet die PIN-Abfrage für die jeweilige Aktion
  pinAbfrageStarten(typ: TransaktionsTyp): void {
    this.nachrichtenLeeren();
    this.transaktionsPin = '';
    this.offeneTransaktion.set(typ);
  }

  pinAbfrageAbbrechen(): void {
    this.transaktionsPin = '';
    this.offeneTransaktion.set(null);
  }

  // Führt die gewählte Aktion nach PIN-Eingabe aus
  transaktionMitPinBestaetigen(): void {
    const typ = this.offeneTransaktion();
    if (!typ || !this.transaktionsPin) return;

    const pin = this.transaktionsPin;
    this.transaktionsPin = ''; // PIN sofort nach Auslesen leeren

    if (typ === 'einzahlen') {
      this.einzahlenAusfuehren(pin);
    } else if (typ === 'auszahlen') {
      this.auszahlenAusfuehren(pin);
    } else if (typ === 'ueberweisen') {
      this.ueberweisenAusfuehren(pin);
    }
  }

  private einzahlenAusfuehren(pin: string): void {
    const aktuellesKonto = this.konto();
    if (!aktuellesKonto || !this.buchungsBetrag) return;

    const betrag = this.buchungsBetrag;
    this.bankService.einzahlen({
      kontoID: aktuellesKonto.kontoID,
      betrag: betrag,
      pin: pin
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto.set({ ...aktuellesKonto, saldo: neuerSaldo });
        this.erfolgMeldung.set(`${betrag.toFixed(2)} € wurden eingezahlt.`);
        this.buchungsBetrag = null;
        this.offeneTransaktion.set(null);
      },
      error: (err) => this.zeigeFehler(err)
    });
  }

  private auszahlenAusfuehren(pin: string): void {
    const aktuellesKonto = this.konto();
    if (!aktuellesKonto || !this.buchungsBetrag) return;

    const betrag = this.buchungsBetrag;
    this.bankService.auszahlen({
      kontoID: aktuellesKonto.kontoID,
      betrag: betrag,
      pin: pin
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto.set({ ...aktuellesKonto, saldo: neuerSaldo });
        this.erfolgMeldung.set(`${betrag.toFixed(2)} € wurden ausgezahlt.`);
        this.buchungsBetrag = null;
        this.offeneTransaktion.set(null);
      },
      error: (err) => this.zeigeFehler(err)
    });
  }

  private ueberweisenAusfuehren(pin: string): void {
    const aktuellesKonto = this.konto();
    if (!aktuellesKonto || !this.empfaengerID || !this.ueberweisungBetrag) return;

    const betrag = this.ueberweisungBetrag;
    const zielID = this.empfaengerID;

    this.bankService.ueberweisen({
      senderID: aktuellesKonto.kontoID,
      empfaengerKontonummer: zielID,
      betrag: betrag,
      zweck: this.verwendungszweck,
      pin: pin
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto.set({ ...aktuellesKonto, saldo: neuerSaldo });
        this.erfolgMeldung.set(`${betrag.toFixed(2)} € wurden an Konto-ID ${zielID} überwiesen.`);
        this.empfaengerID = null;
        this.ueberweisungBetrag = null;
        this.verwendungszweck = '';
        this.offeneTransaktion.set(null);
      },
      error: (err) => this.zeigeFehler(err)
    });
  }

  private nachrichtenLeeren(): void {
    this.fehlerMeldung.set('');
    this.erfolgMeldung.set('');
  }

  private zeigeFehler(err: any): void {
    this.fehlerMeldung.set(
      typeof err.error === 'string'
        ? err.error
        : 'Es ist ein unerwarteter Fehler aufgetreten.'
    );
  }
}
