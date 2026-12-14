import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BuchungRequest, KontoInfo, UeberweisungRequest } from '../models/bank.model';

@Injectable({
  providedIn: 'root'
})
export class BankService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api';

  getKontoInfo(kontoID: number): Observable<KontoInfo> {
    return this.http.get<KontoInfo>(`${this.apiUrl}/konten/${kontoID}`);
  }

  einzahlen(daten: BuchungRequest): Observable<number> {
    return this.http.post<number>(`${this.apiUrl}/einzahlen`, daten);
  }

  auszahlen(daten: BuchungRequest): Observable<number> {
    return this.http.post<number>(`${this.apiUrl}/auszahlen`, daten);
  }

  ueberweisen(daten: UeberweisungRequest): Observable<number> {
    return this.http.post<number>(`${this.apiUrl}/ueberweisungen`, daten);
  }
}
