## Lernfeld 08

`Daten bereitstellen, Daten verarbeiten und wieder bereitstellen`

Link zum Lernfeld: [Lernfeld 08](https://moodle.itech-bs14.de/mod/page/view.php?id=41383)

---
# Pipeline Workflow
[![Tests bei Push](https://github.com/gruppe-15-org/Bank_Projekt/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/gruppe-15-org/Bank_Projekt/actions/workflows/ci.yml)

---
## Starten der Anwendnung
Die Anwendung kann über die `Main`Klasse gestartet werden. Dabei wird automatisch auch überprüft, ob eine Datenbank-Verbindung hergestellt werden kann.

### Datenbank Anmeldedaten
Die `DatenbankConnection` Klasse bekommt die Anmeldedaten aus einer `.env` Datei. Diese ist per Default nicht im Projekt enthalten. Dazu muss im Root-Ordner eine `.env` Datei erstellt werden und die Credentials müssen hinzugefügt werden. Die Credentials sind in der Dokumentation zu finden.

---

## Weitere Informationen
Ein paar Informationen zum Projekt.
###  Projektidee
Im Lernfeld 08 sollen wir Software entwickeln, die sich an den SDLC orientiert. Als Softwareprodukt haben wir uns für eine Bankanwendung entschieden, da das Lernfeld eine Benutzung von einer objekt-orientierten Programmiersprache erfordert. Die Bankanwendung soll die grundlegenden Funktionen einer Bank wie, das Ein- und Auszahlen von Geld, das Überweisen an ein anderes Konto sowie die Verwaltung von Transaktionen ermöglichen. Dabei haben wir eine CI/CD Pipeline integriert, die sicherstellt das unser Code auch korrekt und sauber verwendbar ist.

### Dokumentation
Eine Dokumentation zu den einzelnden implementierten Funktionen befindet sich auf Notion: [Notion Dokumentation - Lernfeld 08- Szenario A](https://app.notion.com/p/Dokumentation-4288a17876a3804a8249cde6a174aca5?source=copy_link).

---
*Last Updated: [2026-12-04]*

Link zum Lernfeld: [Lernfeld 08](https://moodle.itech-bs14.de/mod/page/view.php?id=41383)

---
# Pipeline Workflow
[![Tests bei Push](https://github.com/gruppe-15-org/Bank_Projekt/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/gruppe-15-org/Bank_Projekt/actions/workflows/ci.yml)

---
## Starten der Anwendnung
Die Anwendung kann über die `Main`Klasse gestartet werden. Dabei wird automatisch auch überprüft, ob eine Datenbank-Verbindung hergestellt werden kann.

### Datenbank Anmeldedaten
Die `DatenbankConnection` Klasse bekommt die Anmeldedaten aus einer `.env` Datei. Diese ist per Default nicht im Projekt enthalten (steht in der `.gitignore`). Dazu muss im Root-Ordner eine `.env` Datei erstellt werden: `.env.example` kopieren, in `.env` umbenennen und die Credentials eintragen. Die Credentials sind in der Dokumentation zu finden.

### Verbindung über SSH-Tunnel
Ist in der `.env` ein `SSH_HOST` gesetzt, baut `DatenbankConnection` beim ersten Zugriff automatisch einen SSH-Tunnel zum Pi auf (wie im DbVisualizer) und verbindet sich dann mit der MariaDB. Der lokale Port wird automatisch gewählt, der Tunnel wird beim Beenden der Anwendung geschlossen.

| Variable | Bedeutung | Standard |
|---|---|---|
| `SSH_HOST`, `SSH_PORT` | Adresse des Pi | Port 22 |
| `SSH_USER`, `SSH_PASSWORD` | Linux-Login auf dem Pi | |
| `SSH_KNOWN_HOSTS` | optional: known_hosts-Datei, dann wird der Server-Schlüssel geprüft | aus |
| `DB_HOST`, `DB_PORT` | Datenbank aus Sicht des Pi | `127.0.0.1`, `3306` |
| `DB_NAME` | Datenbankname | `bankprojekt` |
| `DB_USER`, `DB_PASSWORD` | Datenbank-Login (nicht das SSH-Login!) | |
| `DB_SSL_MODE` | MariaDB-`sslMode` | `trust` |

Ohne `SSH_HOST` wird wie bisher direkt über `DB_URL` verbunden. Ein Verbindungstest ist über `DatenbankConnection` (Run in der IDE) oder beim Start von `Main` möglich.

### Bedienung des Terminals
Konten, Salden und Buchungen liegen in der Datenbank (Schema unverändert, siehe `SQL_Code`). Die Datenbankzugriffe stehen in `KontoRepository`.

- **Login:** Kontonummer (z. B. `GiK-1200000001`) und PIN. Die PIN wird in der DB als `SHA2(PIN + salt)` gegen `pin_hash` geprüft, nur aktive Konten (`aktiv = 'y'`) können sich anmelden. Nach 3 Fehlversuchen beendet sich das Programm.
- **Ein-/Auszahlen und Überweisen** ändern `tbl_konten.saldo` und schreiben eine Zeile in `tbl_transaktionen` (Typ 1 Einzahlung, 2 Auszahlung, 3 Überweisung) in einer Datenbank-Transaktion.
- **Auszahlen/Überweisen** ist bis zum Dispolimit des Kontos möglich (`saldo >= -dispolimit`).
- **Festgeldkonto** (Kontoart 4): Zinssatz 4 % p.a., das Geld ist ab `eroeffnung` 1 Jahr gesperrt (die DB hat dafür keine eigene Spalte).
- **Kontoauszug:** zeigt die letzten 20 Buchungen des Kontos.

---

## Weitere Informationen
Ein paar Informationen zum Projekt.
###  Projektidee
Im Lernfeld 08 sollen wir Software entwickeln, die sich an den SDLC orientiert. Als Softwareprodukt haben wir uns für eine Bankanwendung entschieden, da das Lernfeld eine Benutzung von einer objekt-orientierten Programmiersprache erfordert. Die Bankanwendung soll die grundlegenden Funktionen einer Bank wie, das Ein- und Auszahlen von Geld, das Überweisen an ein anderes Konto sowie die Verwaltung von Transaktionen ermöglichen. Dabei haben wir eine CI/CD Pipeline integriert, die sicherstellt das unser Code auch korrekt und sauber verwendbar ist.

### Dokumentation
Eine Dokumentation zu den einzelnden implementierten Funktionen befindet sich auf Notion: [Notion Dokumentation - Lernfeld 08- Szenario A](https://app.notion.com/p/Dokumentation-4288a17876a3804a8249cde6a174aca5?source=copy_link).

---
*Last Updated: [2026-12-04]*

---