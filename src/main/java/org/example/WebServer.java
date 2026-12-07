package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Kleine Weboberfläche für Überweisungen (nutzt den JDK-eigenen HttpServer).
 * Start: WebServer.main(...) und dann http://localhost:8080 öffnen.
 */
public class WebServer {

    private static final int PORT = 8080;
    // Alle Buchungen laufen über diese Sperre, damit zwei Anfragen gleichzeitig nichts durcheinanderbringen
    private static final Object LOCK = new Object();

    public static void main(String[] args) throws IOException {
        start();
    }

    public static void start() throws IOException {
        // Nur an localhost gebunden: es gibt noch keine Anmeldung, also nicht ins Netzwerk öffnen!
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", PORT), 0);
        server.createContext("/", WebServer::seite);
        server.createContext("/api/kunden", WebServer::kundenListe);
        server.createContext("/api/ueberweisung", WebServer::ueberweisung);
        server.start();
        System.out.println("Weboberfläche läuft auf http://localhost:" + PORT);
    }

    // ---------- Handler ----------

    private static void seite(HttpExchange ex) throws IOException {
        if (!ex.getRequestURI().getPath().equals("/")) {
            senden(ex, 404, "text/plain; charset=utf-8", "Nicht gefunden");
            return;
        }
        senden(ex, 200, "text/html; charset=utf-8", HTML);
    }

    private static <Kunde> void kundenListe(HttpExchange ex) throws IOException {
        StringJoiner json = new StringJoiner(",", "[", "]");
        synchronized (LOCK) {
            for (Kunde kunde : KundenVerwaltung.alle().values()) {
                json.add("{\"nr\":" + k.getKundennummer()
                        + ",\"name\":\"" + esc(k.getName()) + "\""
                        + ",\"kontostand\":" + k.getKonto().getKontostand() + "}");
            }
        }
        senden(ex, 200, "application/json; charset=utf-8", json.toString());
    }

    private static void ueberweisung(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) {
            senden(ex, 405, "application/json; charset=utf-8", antwort(false, "Nur POST erlaubt."));
            return;
        }
        try {
            Map<String, String> form = formLesen(ex);
            int vonNr = Integer.parseInt(form.getOrDefault("von", ""));
            int nachNr = Integer.parseInt(form.getOrDefault("nach", ""));
            long betrag = eurosZuCent(form.getOrDefault("betrag", ""));

            Kunde von = KundenVerwaltung.get(vonNr);
            Kunde nach = KundenVerwaltung.get(nachNr);
            if (von == null || nach == null) {
                throw new IllegalArgumentException("Absender oder Empfänger unbekannt.");
            }
            if (vonNr == nachNr) {
                throw new IllegalArgumentException("Absender und Empfänger dürfen nicht gleich sein.");
            }

            synchronized (LOCK) {
                new Ueberweisung(von.getKonto(), nach.getKonto(), betrag).ausfuehren();
            }
            senden(ex, 200, "application/json; charset=utf-8",
                    antwort(true, "Überwiesen an " + nach.getName() + "."));
        } catch (NumberFormatException e) {
            senden(ex, 400, "application/json; charset=utf-8", antwort(false, "Ungültige Eingabe."));
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Fehlermeldungen aus Konto ("Nicht genug Guthaben." usw.)
            senden(ex, 400, "application/json; charset=utf-8", antwort(false, e.getMessage()));
        }
    }

    // ---------- Hilfsmethoden ----------

    /** "12,50" oder "12.5" -> 1250 Cent. Mehr als 2 Nachkommastellen werden abgelehnt. */
    private static long eurosZuCent(String text) {
        try {
            BigDecimal euro = new BigDecimal(text.trim().replace(',', '.'));
            return euro.movePointRight(2).longValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Betrag darf höchstens 2 Nachkommastellen haben.");
        }
    }

    private static Map<String, String> formLesen(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String paar : body.split("&")) {
            String[] kv = paar.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private static String antwort(boolean ok, String nachricht) {
        return "{\"ok\":" + ok + ",\"nachricht\":\"" + esc(nachricht) + "\"}";
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static void senden(HttpExchange ex, int status, String typ, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", typ);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    // ---------- Die Seite ----------

    private static final String HTML = """
            <!doctype html>
            <html lang="de">
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Mini Bank – Überweisung</title>
            <style>
              :root { --blau:#1f4e9c; --grau:#f3f5f9; --text:#1c2230; }
              * { box-sizing: border-box; }
              body { margin:0; font-family: system-ui, sans-serif; background:var(--grau); color:var(--text); }
              header { background:var(--blau); color:#fff; padding:16px 24px; font-size:1.25rem; font-weight:600; }
              main { max-width:760px; margin:24px auto; padding:0 16px; display:grid; gap:20px; }
              section { background:#fff; border-radius:10px; padding:20px; box-shadow:0 1px 4px rgba(0,0,0,.08); }
              h2 { margin:0 0 14px; font-size:1.05rem; }
              label { display:block; font-size:.85rem; margin:12px 0 4px; color:#556; }
              select, input { width:100%; padding:10px; font-size:1rem; border:1px solid #c5ccd8; border-radius:6px; }
              button { margin-top:18px; width:100%; padding:12px; font-size:1rem; font-weight:600;
                       background:var(--blau); color:#fff; border:0; border-radius:6px; cursor:pointer; }
              button:disabled { opacity:.6; cursor:wait; }
              table { width:100%; border-collapse:collapse; }
              th, td { text-align:left; padding:8px 4px; border-bottom:1px solid #e6e9f0; }
              td.betrag, th.betrag { text-align:right; font-variant-numeric: tabular-nums; }
              #meldung { margin-top:14px; padding:10px 12px; border-radius:6px; display:none; }
              #meldung.ok { display:block; background:#e5f5e9; color:#175c2b; }
              #meldung.fehler { display:block; background:#fde8e8; color:#8a1c1c; }
            </style>
            </head>
            <body>
            <header>€€€ Mini Bank – Überweisung</header>
            <main>
              <section>
                <h2>Neue Überweisung</h2>
                <form id="form">
                  <label for="von">Von (Absender)</label>
                  <select id="von"></select>
                  <label for="nach">An (Empfänger)</label>
                  <select id="nach"></select>
                  <label for="betrag">Betrag in €</label>
                  <input id="betrag" inputmode="decimal" placeholder="z. B. 25,50" required>
                  <button type="submit" id="senden">Überweisen</button>
                </form>
                <div id="meldung"></div>
              </section>
              <section>
                <h2>Kontostände</h2>
                <table>
                  <thead><tr><th>Nr.</th><th>Name</th><th class="betrag">Kontostand</th></tr></thead>
                  <tbody id="tabelle"></tbody>
                </table>
              </section>
            </main>
            <script>
              const euro = c => (c / 100).toLocaleString('de-DE', { style: 'currency', currency: 'EUR' });
              const $ = id => document.getElementById(id);

              function optionen(select, kunden) {
                const alt = select.value;
                select.innerHTML = '';
                for (const k of kunden) {
                  const o = document.createElement('option');
                  o.value = k.nr;
                  o.textContent = k.nr + ' – ' + k.name;
                  select.appendChild(o);
                }
                if (alt) select.value = alt;
              }

              async function laden() {
                const kunden = await (await fetch('/api/kunden')).json();
                const erstesMal = $('von').options.length === 0;
                optionen($('von'), kunden);
                optionen($('nach'), kunden);
                if (erstesMal && kunden.length > 1) $('nach').selectedIndex = 1;

                const body = $('tabelle');
                body.innerHTML = '';
                for (const k of kunden) {
                  const tr = document.createElement('tr');
                  for (const [text, klasse] of [[k.nr, ''], [k.name, ''], [euro(k.kontostand), 'betrag']]) {
                    const td = document.createElement('td');
                    td.textContent = text;
                    if (klasse) td.className = klasse;
                    tr.appendChild(td);
                  }
                  body.appendChild(tr);
                }
              }

              function zeige(ok, text) {
                const m = $('meldung');
                m.className = ok ? 'ok' : 'fehler';
                m.textContent = text;
              }

              $('form').addEventListener('submit', async e => {
                e.preventDefault();
                $('senden').disabled = true;
                try {
                  const daten = new URLSearchParams({
                    von: $('von').value, nach: $('nach').value, betrag: $('betrag').value
                  });
                  const r = await fetch('/api/ueberweisung', { method: 'POST', body: daten });
                  const j = await r.json();
                  zeige(j.ok, j.nachricht);
                  if (j.ok) $('betrag').value = '';
                  await laden();
                } catch (err) {
                  zeige(false, 'Server nicht erreichbar.');
                } finally {
                  $('senden').disabled = false;
                }
              });

              laden();
            </script>
            </body>
            </html>
            """;
}