package dev.vamshi.docs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SearchTest {
    @Autowired MockMvc http;

    private ResultActions search(String question) throws Exception {
        return http.perform(post("/api/search").contentType("application/json")
            .content("{\"question\":\"" + question + "\"}"));
    }

    @Test void retrievesTheOriginalRetryInstructionFirst() throws Exception {
        search("When does the client retry a failed request?").andExpect(status().isOk())
            .andExpect(jsonPath("$[0].documentId").value("client-retry"))
            .andExpect(jsonPath("$[0].text").value("Retry a failed GET request once when the upstream service returns 503."));
    }

    @Test void skipsUnrelatedQuestions() throws Exception {
        search("Rotate signing certificates").andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test void rejectsBlankInput() throws Exception {
        search("   ").andExpect(status().isBadRequest());
    }
}
