package com.ai.supportanalyzer.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TicketRequest(
    @NotBlank(message = "Please enter an IT problem description.")
    @Size(min = 10, max = 5000, message = "Description must be between 10 and 5000 characters.")
    String description
) {
}
