import { Component, inject, signal } from '@angular/core';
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
export class App {
  private bankService = inject(BankService);

  // Startet jetzt leer statt mit 1
  ausgewaehlteKontoID: number | null = null;

  konto = signal<KontoInfo | null>(null);
  fehlerMeldung = signal<string>('');
  erfolgMeldung = signal<string>('');

  // Formularfelder
  buchungsBetrag: number | null = null;
  empfaengerID: number | null = null;
  ueberweisungBetrag: number | null = null;
  verwendungszweck: string = '';

  kontoLaden(): void {
    this.nachrichtenLeeren();
    if (!this.ausgewaehlteKontoID) {
      this.fehlerMeldung.set('Bitte eine gültige Konto-ID eingeben.');
      return;
    }

    this.bankService.getKontoInfo(this.ausgewaehlteKontoID).subscribe({
      next: (daten) => {
        this.konto.set(daten);
      },
      error: (err) => {
        this.konto.set(null);
        this.fehlerMeldung.set(
          typeof err.error === 'string' ? err.error : 'Konto konnte nicht geladen werden.'
        );
      }
    });
  }

  einzahlen(): void {
    const aktuellesKonto = this.konto();
    if (!aktuellesKonto || !this.buchungsBetrag) return;
    this.nachrichtenLeeren();

    const betrag = this.buchungsBetrag;
    this.bankService.einzahlen({
      kontoID: aktuellesKonto.kontoID,
      betrag: betrag
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto.set({ ...aktuellesKonto, saldo: neuerSaldo });
        this.erfolgMeldung.set(`${betrag.toFixed(2)} € wurden eingezahlt.`);
        this.buchungsBetrag = null;
      },
      error: (err) => this.zeigeFehler(err)
    });
  }

  auszahlen(): void {
    const aktuellesKonto = this.konto();
    if (!aktuellesKonto || !this.buchungsBetrag) return;
    this.nachrichtenLeeren();

    const betrag = this.buchungsBetrag;
    this.bankService.auszahlen({
      kontoID: aktuellesKonto.kontoID,
      betrag: betrag
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto.set({ ...aktuellesKonto, saldo: neuerSaldo });
        this.erfolgMeldung.set(`${betrag.toFixed(2)} € wurden ausgezahlt.`);
        this.buchungsBetrag = null;
      },
      error: (err) => this.zeigeFehler(err)
    });
  }

  ueberweisen(): void {
    const aktuellesKonto = this.konto();
    if (!aktuellesKonto || !this.empfaengerID || !this.ueberweisungBetrag) return;
    this.nachrichtenLeeren();

    const betrag = this.ueberweisungBetrag;
    const zielID = this.empfaengerID;

    this.bankService.ueberweisen({
      senderID: aktuellesKonto.kontoID,
      empfaengerKontonummer: zielID,
      betrag: betrag,
      zweck: this.verwendungszweck
    }).subscribe({
      next: (neuerSaldo) => {
        this.konto.set({ ...aktuellesKonto, saldo: neuerSaldo });
        this.erfolgMeldung.set(`${betrag.toFixed(2)} € wurden an Konto-ID ${zielID} überwiesen.`);
        this.empfaengerID = null;
        this.ueberweisungBetrag = null;
        this.verwendungszweck = '';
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
