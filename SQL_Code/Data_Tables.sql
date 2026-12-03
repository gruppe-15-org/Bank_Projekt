-- Daten für die Tabellen der ersten Ebene

-- Daten für die Tabelle der Transaktionsarten
INSERT INTO tbl_transaktionsarten
    (typID, beschreibung, alleinstehend)
VALUES (1, 'Einzahlung', 'y'),
       (2, 'Auszahlung', 'y'),
       (3, 'Überweisung', 'n'),
       (4, 'Echtzeitüberweisung', 'n'),
       (5, 'Dauerauftrag', 'n'),
       (6, 'Lastschrift', 'n'),
       (7, 'Zinsgutschrift', 'y'),
       (8, 'Dispozinsen', 'y'),
       (9, 'Kontoführungsgebühr', 'y'),
       (10, 'Kartenzahlung', 'y'),
       (11, 'Umbuchung', 'n'),
       (12, 'Rückerstattung', 'y');

-- Daten für die Tabelle der Kunden
INSERT INTO tbl_kunden
    (vorname, nachname, geburtsdatum, telefonnr, erstellungsdatum)
VALUES ('Peter', 'Müller', '1985-04-12', '015200000001', CURDATE()),
       ('Markus', 'Rühl', '1972-06-18', '015200000002', CURDATE()),
       ('Frank Walter', 'Steinmeier', '1956-01-05', '015200000003', CURDATE()),
       ('Fixi', 'Hartmann', '1995-08-23', '015200000004', CURDATE()),
       ('Lexi', 'Hartmann', '1998-11-04', '015200000005', CURDATE()),
       ('Jay', 'Z', '1969-09-10', '015200000006', CURDATE()),
       ('Walter', 'Frosch', '1950-03-21', '015200000007', CURDATE()),
       ('Rainer', 'Winkler', '1989-07-14', '015200000008', CURDATE()),
       ('Jeffrey', 'Meyer', '1997-12-08', '015200000009', CURDATE()),
       ('Kordula', 'Grün', '1992-05-30', '015200000010', CURDATE());

-- Datem für die Tabelle der Kontoarten
INSERT INTO tbl_kontoarten
    (kontoartID, beschreibung, dispozins, maxDispolimit)
VALUES (1, 'Girokonto', 10.50, 3000.00),       -- GiK
       (2, 'Sparkonto', NULL, 0.00),           -- SpK
       (3, 'Tagesgeldkonto', NULL, 0.00),      -- TgK
       (4, 'Festgeldkonto', NULL, 0.00),       -- FgK
       (5, 'Geschäftskonto', 12.50, 25000.00), -- GeK
       (6, 'Jugendkonto', NULL, 0.00),         -- JgK
       (7, 'Studentenkonto', 7.50, 1000.00),   -- StK
       (8, 'Basiskonto', NULL, 0.00),          -- BaK
       (9, 'Premiumkonto', 5.50, 10000.00),    -- PrK
       (10, 'Kreditkartenkonto', NULL, 5000.00);
-- KrK


-- Daten für die Tabelle der zweiten Ebene

-- Daten für die Tabelle der Konten
INSERT INTO tbl_konten
(kundeID, kontoartID, kontonummer, iban, saldo, eroeffnung, aktiv, dispolimit)
VALUES

    -- Girokonten (ID 1)
    (1, 1, 'GiK-1200000001', 'DE00123456781200000001', 2450.50, CURDATE(), 'y', 1500.00),
    (2, 1, 'GiK-1200000002', 'DE00123456781200000002', 18500.00, CURDATE(), 'y', 3000.00),
    (3, 1, 'GiK-1200000003', 'DE00123456781200000003', 42000.00, CURDATE(), 'y', 3000.00),
    (4, 1, 'GiK-1200000004', 'DE00123456781200000004', 1250.75, CURDATE(), 'y', 1000.00),
    (5, 1, 'GiK-1200000005', 'DE00123456781200000005', 870.25, CURDATE(), 'y', 500.00),
    (6, 1, 'GiK-1200000006', 'DE00123456781200000006', 250000.00, CURDATE(), 'y', 3000.00),
    (7, 1, 'GiK-1200000007', 'DE00123456781200000007', 3200.00, CURDATE(), 'y', 1500.00),
    (8, 1, 'GiK-1200000008', 'DE00123456781200000008', -350.50, CURDATE(), 'y', 1000.00),
    (9, 1, 'GiK-1200000009', 'DE00123456781200000009', 4500.00, CURDATE(), 'y', 2000.00),
    (10, 1, 'GiK-1200000010', 'DE00123456781200000010', 6700.25, CURDATE(), 'y', 2500.00),

    -- Sparkonten (ID 2)
    (1, 2, 'SpK-1200000001', 'DE00123456782200000001', 12500.00, CURDATE(), 'y', 0.00),
    (4, 2, 'SpK-1200000002', 'DE00123456782200000002', 3500.00, CURDATE(), 'y', 0.00),
    (7, 2, 'SpK-1200000003', 'DE00123456782200000003', 22500.00, CURDATE(), 'y', 0.00),
    (10, 2, 'SpK-1200000004', 'DE00123456782200000004', 18000.00, CURDATE(), 'y', 0.00),

    -- Tagesgeldkonten (ID 3)
    (2, 3, 'TgK-1200000001', 'DE00123456783200000001', 50000.00, CURDATE(), 'y', 0.00),
    (3, 3, 'TgK-1200000002', 'DE00123456783200000002', 75000.00, CURDATE(), 'y', 0.00),
    (6, 3, 'TgK-1200000003', 'DE00123456783200000003', 500000.00, CURDATE(), 'y', 0.00),

    -- Festgeldkonten (ID 4)
    (1, 4, 'FgK-1200000001', 'DE00123456780200000001', 25000.00, CURDATE(), 'y', 0.00),
    (3, 4, 'FgK-1200000002', 'DE00123456780200000002', 100000.00, CURDATE(), 'y', 0.00),

    -- Geschaeftskonten (ID 5)
    (2, 5, 'GeK-1200000001', 'DE00123456784200000001', 32500.00, CURDATE(), 'y', 15000.00),
    (6, 5, 'GeK-1200000002', 'DE00123456784200000002', 1250000.00, CURDATE(), 'y', 25000.00),

    -- Jugendkonten (ID 6)
    (5, 6, 'JgK-1200000001', 'DE00123456785200000001', 150.00, CURDATE(), 'n', 0.00),

    -- Studentenkonten (ID 7)
    (9, 7, 'StK-1200000001', 'DE00123456786200000001', 850.00, CURDATE(), 'y', 750.00),

    -- Basiskonten (ID 8)
    (8, 8, 'BaK-1200000001', 'DE00123456787200000001', 50.00, CURDATE(), 'y', 0.00),

    -- Premiumkonten (ID 9)
    (6, 9, 'PrK-1200000001', 'DE00123456788200000001', 150000.00, CURDATE(), 'y', 10000.00),

    -- Kreditkartenkonten (ID 10)
    (3, 10, 'KrK-1200000001', 'DE00123456789200000001', -750.00, CURDATE(), 'y', 2000.00),
    (6, 10, 'KrK-1200000002', 'DE00123456789200000002', -2500.00, CURDATE(), 'y', 5000.00);