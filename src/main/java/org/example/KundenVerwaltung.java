package org.example;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gemeinsamer Speicher für die Kunden, damit Terminal (Bank) und Weboberfläche
 * mit denselben Konten arbeiten. Schlüssel ist die Kundennummer.
 */
public class KundenVerwaltung {

    private static final Map<Integer, Kunde> KUNDEN = new LinkedHashMap<>();

    static {
        KUNDEN.put(1001, new Kunde(1001, "Matthias Müller"));
        KUNDEN.put(1002, new Kunde(1002, "Bryan Peters"));
        KUNDEN.put(1003, new Kunde(1003, "Mario Barth"));
        KUNDEN.put(1004, new Kunde(1004, "Peter Lustig"));
    }

    private KundenVerwaltung() {
    }

    public static Map<Integer, Kunde> alle() {
        return Collections.unmodifiableMap(KUNDEN);
    }

    public static Kunde get(int kundennummer) {
        return KUNDEN.get(kundennummer);
    }
}