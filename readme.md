# Lernfeld 08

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

---