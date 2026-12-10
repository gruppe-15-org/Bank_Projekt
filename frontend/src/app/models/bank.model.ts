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

export interface BuchungRequest {
  kontoID: number;
  betrag: number;
}

export interface UeberweisungRequest {
  senderID: number;
  empfaengerKontonummer: number;
  betrag: number;
  zweck: string;
}
