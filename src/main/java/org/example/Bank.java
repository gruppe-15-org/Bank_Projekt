package org.example;

import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Map;
import java.util.Scanner;

public class Bank {
    public static void terminalausgabe() {
        Scanner sc = new Scanner(System.in);

        // Die 4 Kunden, Schlüssel ist die Kundennummer
        Map<Integer, Kunde> kunden = new HashMap<>(); // Schlüssel ist die Kundennummer, Wert ist der Kunde
        kunden.put(1001, new Kunde(1001, "Matthias Müller"));
        kunden.put(1002, new Kunde(1002, "Bryan Peters"));
        kunden.put(1003, new Kunde(1003, "Mario Barth"));
        kunden.put(1004, new Kunde(1004, "Peter Lustig"));

        // Login: so lange fragen, bis ein Kunde gefunden wurde
        Kunde kunde = null;
        while (kunde == null) {
            System.out.println("Bitte Kundennummer eingeben (0 = Abbrechen):");
            try {
                int nummer = sc.nextInt();
                if (nummer == 0) {
                    System.out.println("Einen Schönen Tag noch! Ihre Bank!");
                    return;
                }
                kunde = kunden.get(nummer);
                if (kunde == null) {
                    System.out.println("Kundennummer unbekannt.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Ungültige Eingabe, bitte nur Zahlen eingeben!");
                sc.nextLine();
            }
        }
        System.out.println("Willkommen, " + kunde.getName() + "!");
        Konto konto = kunde.getKonto();
        Festgeldkonto festgeldkonto = kunde.getFestgeldkonto();

        boolean run = true;
        while (run) {
            try {
                System.out.println("€€€--Mini Bankterminal--€€€");
                System.out.println("1.) Guthaben anzeigen");
                System.out.println("2.) Einzahlen");
                System.out.println("3.) Auszahlen");
                System.out.println("4.) Zinsprognose");
                System.out.println("5.) Festgeldkonto anzeigen");
                System.out.println("6.) Überweisen");
                System.out.println("0.) Beenden");
                System.out.println("Bitte wählen Sie eine Option");
                int auswahl = sc.nextInt();

                switch (auswahl) { // cases für jede der wählbaren Optionen
                    case 1 ->
                            System.out.println("Ihr aktueller Kontostand beträgt " + konto.getKontostand() / 100.0 + "€"); // geteilt durch 100, wei
                    case 2 -> {
                        System.out.println("Wie viel Geld möchten Sie einzahlen?");
                        long einzahlen = Math.round(sc.nextDouble() * 100); // Euro in Cent
                        konto.einzahlen(einzahlen);
                        System.out.println("Ihr Kontostand beträgt nun: " + konto.getKontostand() / 100.0 + "€");
                    }
                    case 3 -> {
                        System.out.println("Wie viel Geld möchten Sie auszahlen?");
                        long auszahlen = Math.round(sc.nextDouble() * 100); // Euro in Cent
                        konto.auszahlen(auszahlen);
                        System.out.println("Ihr Kontostand beträgt nun: " + konto.getKontostand() / 100.0 + "€");
                    }
                    case 4 -> {
                        System.out.println("Der Zinssatz beträgt 4% p.a.");
                        System.out.println("Wie viele Jahre willst du dein Geld anlegen?");
                        int jahre = sc.nextInt();
                        long prognose = konto.getKontostand();

                        for (int jahr = 1; jahr <= jahre; jahr++) {
                            prognose = Math.round(prognose * 1.04); // auf ganze Cent runden
                            System.out.println(jahr + ". Jahr: " + prognose / 100.0 + " EUR");
                        }
                    }
                    case 5 -> {
                        System.out.println("Festgeldkonto");
                        System.out.println("Kontostand: " + festgeldkonto.getKontostand() / 100.0 + "€");
                        System.out.printf("Zinssatz: %.2f%% p.a.%n", festgeldkonto.getZinssatz() * 100);
                        System.out.println("Gesperrt bis: " + festgeldkonto.getLaufzeitEnde());
                        System.out.println("Jahreszinsen: " + festgeldkonto.jahreszinsen() / 100.0 + "€");
                    }
                    case 6 -> {
                        System.out.println("Kundennummer des Empfängers:");
                        int empfaengerNr = sc.nextInt();
                        Kunde empfaenger = kunden.get(empfaengerNr);
                        if (empfaenger == null) {
                            System.out.println("Empfänger unbekannt.");
                        } else {
                            System.out.println("Wie viel Geld möchten Sie überweisen?");
                            long betrag = Math.round(sc.nextDouble() * 100); // Euro in Cent
                            new Ueberweisung(konto, empfaenger.getKonto(), betrag).ausfuehren();
                            System.out.println("Überwiesen an " + empfaenger.getName() + ". Ihr Kontostand beträgt nun: "
                                    + konto.getKontostand() / 100.0 + "€");
                        }
                    }
                    case 0 -> {
                        System.out.println("Einen Schönen Tag noch! Ihre Bank!");
                        run = false;
                    }
                    default -> System.out.println("Ungültige Auswahl, bitte erneut versuchen.");
                }

                if (run) {
                    System.out.println();
                    System.out.println("Möchten Sie noch etwas anderes machen?");
                    System.out.println("1.) Zurück zum Menü");
                    System.out.println("2.) Programm beenden");
                    int weiter = sc.nextInt();
                    if (weiter == 2) {
                        System.out.println("Einen Schönen Tag noch! Ihre Bank!");
                        run = false;
                    }
                }
            } catch (InputMismatchException e) { // Wenn zum Beispiel ein String eingegeben wird.
                System.out.println("Ungültige Eingabe, bitte nur Zahlen eingeben!");
                sc.nextLine();
            } catch (
                    IllegalArgumentException e) { // Wenn ein Betrag von 0 oder weniger ein- oder ausgezahlt werden soll (Fehler aus Konto)
                System.out.println("Fehler: " + e.getMessage());
            } catch (
                    IllegalStateException e) {  // Wenn mehr abgehoben werden soll, als auf dem Konto ist (Fehler aus Konto)
                System.out.println("Fehler: " + e.getMessage());
            }
        }
    }
}