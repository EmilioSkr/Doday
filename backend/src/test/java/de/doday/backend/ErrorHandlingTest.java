package de.doday.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Die README verspricht JSON-Fehler mit status, detail und errors. Hier steht der Beweis. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unknownTaskIdIs404WithJson() throws Exception {
        mockMvc.perform(get("/api/tasks/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Aufgabe mit der ID 999999 wurde nicht gefunden."));
        mockMvc.perform(delete("/api/tasks/999999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/habits/999999")).andExpect(status().isNotFound());
    }

    @Test
    void invalidTaskIsReportedPerField() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content("{\"title\":\"  \",\"priority\":\"NORMAL\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Die Eingabe ist ungültig."))
                .andExpect(jsonPath("$.errors.title").value("Der Titel darf nicht leer sein."))
                .andExpect(jsonPath("$.errors.dueDate").value("Das Fälligkeitsdatum fehlt."));
    }

    @Test
    void unreadableBodyAndWrongEnumAreBadRequests() throws Exception {
        mockMvc.perform(post("/api/tasks").contentType("application/json").content("{kaputt"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isString());
        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content("{\"title\":\"x\",\"dueDate\":\"2026-11-20\",\"priority\":\"WICHTIG\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongIdTypeIsBadRequestNotServerError() throws Exception {
        mockMvc.perform(get("/api/tasks/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void unknownPathAndMethodKeepTheirStatusCode() throws Exception {
        mockMvc.perform(get("/api/gibt-es-nicht"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mockMvc.perform(put("/api/tasks"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void patchWithMissingValueIsReportedPerField() throws Exception {
        mockMvc.perform(patch("/api/tasks/1/status").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("Der Status fehlt."));
        mockMvc.perform(patch("/api/habits/1/done").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.done").isString());
    }
}
