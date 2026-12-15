export interface KontoInfo {
  kontoID: number;
  kontoartID: number;
  kontoart: string;
  kontonummer: string;
  iban: string;
  saldo: number;
  dispolimit: number;
  eroeffnung: string;
  kundenname: string;
}

export interface LoginRequest {
  kontoID: number;
  pin: string;
}

export interface BuchungRequest {
  kontoID: number;
  betrag: number;
  pin: string;
}

export interface UeberweisungRequest {
  senderID: number;
  empfaengerKontonummer: number;
  betrag: number;
  zweck: string;
  pin: string;
}
