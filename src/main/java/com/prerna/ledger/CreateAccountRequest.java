package com.prerna.ledger;

import jakarta.validation.constraints.*;

public record CreateAccountRequest(
        @NotBlank @Size(max = 100) String ownerName,
        @NotNull @Pattern(regexp = "[A-Z]{3}") String currency) {
}