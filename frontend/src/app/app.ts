import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

// Angular Material Module
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatTabsModule } from '@angular/material/tabs';
import { MatIconModule } from '@angular/material/icon';

import { BankService } from './services/bank';
import { KontoInfo } from './models/bank.model';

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
export class App implements OnInit {
  private bankService = inject(BankService);

  ausgewaehlteKontoID: number = 1;
  konto: KontoInfo | null = null;

  // Formularfelder
  buchungsBetrag: number | null = null;
  empfaengerID: number | null = null;
  ueberweisungBetrag: number | null = null;
  verwendungszweck: string = '';

  // Rückmeldungen
  fehlerMeldung: string = '';
  erfolgMeldung: string = '';

  ngOnInit(): void {
    this.kontoLaden();
  }

  kontoLaden(): void {
    this.nachrichtenLeeren();
    this.bankService.getKontoInfo(this.ausgewaehlteKontoID).subscribe({
      next: (daten) => {
        this.konto = daten;
      },
      error: (err) => {
        this.konto = null;
        this.fehlerMeldung = typeof err.error === 'string' ? err.error : 'Konto konnte nicht geladen werden.';
      }
    });
  }

  einzahlen(): void {
    if (!this.konto || !this.buchungsBetrag) return;
    this.nachrichtenLeeren();

    this.bankService.einzahlen({
      kontoID: this.konto.kontoID,
      betrag: this.buchungsBetrag
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto!.saldo = neuerSaldo;
        this.erfolgMeldung = `${this.buchungsBetrag?.toFixed(2)} € wurden eingezahlt.`;
        this.buchungsBetrag = null;
      },
      error: (err) => this.zeigeFehler(err)
    });
  }

  auszahlen(): void {
    if (!this.konto || !this.buchungsBetrag) return;
    this.nachrichtenLeeren();

    this.bankService.auszahlen({
      kontoID: this.konto.kontoID,
      betrag: this.buchungsBetrag
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto!.saldo = neuerSaldo;
        this.erfolgMeldung = `${this.buchungsBetrag?.toFixed(2)} € wurden ausgezahlt.`;
        this.buchungsBetrag = null;
      },
      error: (err) => this.zeigeFehler(err)
    });
  }

  ueberweisen(): void {
    if (!this.konto || !this.empfaengerID || !this.ueberweisungBetrag) return;
    this.nachrichtenLeeren();

    this.bankService.ueberweisen({
      senderID: this.konto.kontoID,
      empfaengerKontonummer: this.empfaengerID,
      betrag: this.ueberweisungBetrag,
      zweck: this.verwendungszweck
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto!.saldo = neuerSaldo;
        this.erfolgMeldung = `${this.ueberweisungBetrag?.toFixed(2)} € wurden an Konto-ID ${this.empfaengerID} überwiesen.`;
        this.empfaengerID = null;
        this.ueberweisungBetrag = null;
        this.verwendungszweck = '';
      },
      error: (err) => this.zeigeFehler(err)
    });
  }

  private nachrichtenLeeren(): void {
    this.fehlerMeldung = '';
    this.erfolgMeldung = '';
  }

  private zeigeFehler(err: any): void {
    this.fehlerMeldung = typeof err.error === 'string'
      ? err.error
      : 'Es ist ein unerwarteter Fehler aufgetreten.';
  }
}
