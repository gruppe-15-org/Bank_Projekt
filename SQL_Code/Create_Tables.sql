-- Nutzen der auf dem PI erstellten Datenbank
USE
bankprojekt;


-- Erste Ebene: Tabellen ohne Abhängigkeiten

-- Tabelle für die Kunden
Create Table tbl_kunden
(
    kundeID          int Primary Key AUTO_INCREMENT,
    vorname          varchar(32) NOT NULL,
    nachname         varchar(32) NOT NULL,
    geburtsdatum     date        NOT NULL,
    telefonnr        varchar(20) NOT NULL,
    erstellungsdatum date        NOT NULL,

    -- Check Constraint das sicherstellt, dass die Telefonnummer nur einmal verwendet wird
    Constraint uq_telefonnr_kunde UNIQUE (telefonnr)
);

-- Tabelle für Kontoarten
Create Table tbl_kontoarten
(
    kontoartID   int Primary Key AUTO_INCREMENT,
    beschreibung varchar(50) NOT NULL,
    dispozins    decimal(4, 2),

    -- Unique Constraint, damit kein Typ doppelt angelegt wird
    Constraint uq_beschreibung_art UNIQUE (beschreibung),

    -- Check Constraint, der sicherstellt, dass der Dispozins nicht negativ ist
    Constraint chk_dispo CHECK (dispozins >= 0)
);

-- Tabelle für Transaktionstypen
Create Table tbl_transaktionsarten
(
    typID         int Primary Key AUTO_INCREMENT,
    beschreibung  varchar(50) NOT NULL,
    alleinstehend varchar(1)  NOT NULL,

    -- Check ob es eine alleinstehende Transaktion ist oder nicht
    Constraint chk_alleinstehend Check (alleinstehend in ('y', 'n')),

    -- Unique Constraint, damit kein Typ doppelt angelegt wird
    Constraint uq_beschreibung_typ UNIQUE (beschreibung)
);


-- Zweite Ebene: Tabellen mit Abhängigkeiten aus der 1. Ebene

-- Tabelle für Konten
Create Table tbl_konten
(
    kontoID     int Primary Key AUTO_INCREMENT,
    kundeID     int            NOT NULL,
    kontoartID  int            NOT NULL,
    kontonummer varchar(20)    NOT NULL,
    iban        varchar(22)    NOT NULL,
    saldo       decimal(15, 2) NOT NULL,
    eröffnung   date           NOT NULL,
    aktiv       varchar(1)     NOT NULL,

    -- Foreign Key Constraints für Referenz auf andere Tabellen
    Constraint fk_kunden_konten Foreign Key (kundeID) References tbl_kunden (kundeID),
    Constraint fk_art_konten Foreign Key (kontoartID) References tbl_kontoarten (kontoartID),

    -- Check Constraint zum prüfen, dass aktiv immer y oder n ist
    Constraint chk_aktiv Check (aktiv in ('y', 'n')),

    -- Unique Constraint zum Sicherstellen, dass perönliche Nummern individuell sind
    Constraint uq_iban UNIQUE (iban),
    Constraint uq_kontonr Unique (kontonummer)
);


-- Dritte Ebene: Tabellen mit Abhängigkeiten aus der 2. Ebene

-- Tabelle für Transaktionen
Create Table tbl_transaktionen
(
    transaktionsID    int Primary Key AUTO_INCREMENT,
    senderKontoID     int            NOT NULL,
    empfaengerKontoID int,
    typID             int            NOT NULL,
    betrag            decimal(15, 2) NOT NULL,
    verwendungszweck  varchar(500),

    -- Foreign Key Constraints für Referenz auf andere Tabellen
    Constraint fk_sender_transaktion Foreign Key (senderKontoID) References tbl_konten (kontoID),
    Constraint fk_empfaenger_transaktion Foreign Key (empfaengerKontoID) References tbl_konten (kontoID),
    Constraint fk_typ_transaktion Foreign Key (typID) References tbl_transaktionsarten (typID),

    -- Check Constraint, um sicherzustellen, dass Betrag mehr als "0" ist
    Constraint chk_betrag_transaktion Check (betrag > 0),

    -- Check Constraint, welches sicherstellt, dass sich niemand selbst Geld schicken kann
    CONSTRAINT chk_transaktionen_konten CHECK (
        senderKontoID <> empfaengerKontoID),

    -- Check Constraint, wo sichergestellt wird, dass gewisse Transaktionskonten kein Zielkonto haben
    CONSTRAINT chk_transaktion_art CHECK (
        (empfaengerKontoID IS NULL AND typID IN (1, 2, 7, 8, 9, 10, 12)) -- Bestimmen, sobald tbl_transaktionstypen befüllt ist
            OR (empfaengerKontoID IS NOT NULL AND typID NOT IN (1, 2, 7, 8, 9, 10, 12))
        )
);