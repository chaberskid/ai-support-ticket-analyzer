package com.ai.supportanalyzer;

import com.ai.supportanalyzer.controller.TicketController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TicketController.class)
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointReturnsUpStatus() throws Exception {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"))
            .andExpect(jsonPath("$.service").value("ai-support-ticket-analyzer"));
    }

    @Test
    void analyzeEndpointReturnsNotImplementedForValidRequest() throws Exception {
        String requestBody = """
            {
              "description": "Users cannot reach internal SharePoint after connecting to the VPN."
            }
            """;

        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isNotImplemented())
            .andExpect(jsonPath("$.status").value(501))
            .andExpect(jsonPath("$.error").value("Not Implemented"))
            .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void analyzeEndpointReturnsBadRequestWhenDescriptionIsBlank() throws Exception {
        String requestBody = """
            {
              "description": "   "
            }
            """;

        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Validation Failed"))
            .andExpect(jsonPath("$.errors.description").exists());
    }

    @Test
    void analyzeEndpointReturnsBadRequestWhenDescriptionIsTooShort() throws Exception {
        String requestBody = """
            {
              "description": "Broken"
            }
            """;

        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors.description").value("Description must be between 10 and 5000 characters."));
    }

    @Test
    void analyzeEndpointReturnsBadRequestWhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ invalid json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value("Invalid or missing JSON request body."));
    }
}
