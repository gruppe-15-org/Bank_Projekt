package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class BankIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void postEinzahlen_mitGueltigenDaten_liefertHttp200() throws Exception {
        String jsonRequest = """
                {
                  "kontoID": 1,
                  "betrag": 25.00
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/einzahlen").contentType(MediaType.APPLICATION_JSON).content(jsonRequest)).andExpect(status().isOk());
    }

    @Test
    void postEinzahlen_mitNegativemBetrag_liefertHttp400BadRequest() throws Exception {
        String jsonRequest = """
                {
                  "kontoID": 1,
                  "betrag": -10.00
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/einzahlen").contentType(MediaType.APPLICATION_JSON).content(jsonRequest)).andExpect(status().isBadRequest()).andExpect(content().string("Fehler bei der Einzahlung: Betrag muss positiv sein!"));
    }
}
