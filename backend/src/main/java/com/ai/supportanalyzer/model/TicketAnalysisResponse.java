package com.ai.supportanalyzer.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// @JsonProperty aligns Java camelCase fields with the snake_case JSON keys expected by the frontend.
public record TicketAnalysisResponse(
    String category,
    String priority,
    String summary,
    @JsonProperty("possible_causes") List<String> possibleCauses,
    @JsonProperty("troubleshooting_steps") List<String> troubleshootingSteps,
    @JsonProperty("escalation_recommended") boolean escalationRecommended
) {
}
