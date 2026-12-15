package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BankIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    // --- 1. GET /api/konten/{kontoID} ---

    @Test
    @Order(1)
    void getKonto_mitVorhandenerId_liefertHttp200UndKontoDaten() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/konten/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kontoID").value(1));
    }

    @Test
    @Order(2)
    void getKonto_mitUnbekannterId_liefertHttp400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/konten/99999"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Konto mit der ID 99999 existiert nicht."));
    }

    // --- 2. POST /api/einzahlen ---

    @Test
    @Order(3)
    void postEinzahlen_mitGueltigenDaten_liefertHttp200() throws Exception {
        String jsonRequest = """
                {
                  "kontoID": 1,
                  "betrag": 25.00
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/einzahlen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());
    }

    @Test
    @Order(4)
    void postEinzahlen_mitNegativemBetrag_liefertHttp400() throws Exception {
        String jsonRequest = """
                {
                  "kontoID": 1,
                  "betrag": -10.00
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/einzahlen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(startsWith("Fehler bei der Einzahlung:")));
    }

    // --- 3. POST /api/auszahlen ---

    @Test
    @Order(5)
    void postAuszahlen_mitGueltigenDaten_liefertHttp200() throws Exception {
        String jsonRequest = """
                {
                  "kontoID": 1,
                  "betrag": 10.00
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/auszahlen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());
    }

    @Test
    @Order(6)
    void postAuszahlen_mitNegativemBetrag_liefertHttp400() throws Exception {
        String jsonRequest = """
                {
                  "kontoID": 1,
                  "betrag": -10.00
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/auszahlen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(startsWith("Fehler bei der Auszahlung:")));
    }

    // --- 4. POST /api/ueberweisungen ---

    @Test
    @Order(7)
    void postUeberweisen_mitGueltigenDaten_liefertHttp200() throws Exception {
        String jsonRequest = """
                {
                  "senderID": 1,
                  "empfaengerKontonummer": 2,
                  "betrag": 15.00,
                  "zweck": "Integrationstest"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/ueberweisungen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());
    }

    @Test
    @Order(8)
    void postUeberweisen_mitUnbekanntemEmpfaenger_liefertHttp400() throws Exception {
        String jsonRequest = """
                {
                  "senderID": 1,
                  "empfaengerKontonummer": 99999,
                  "betrag": 15.00,
                  "zweck": "Integrationstest"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/ueberweisungen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Fehler bei der Überweisung: Konto mit der ID 99999 existiert nicht."));
    }
}
