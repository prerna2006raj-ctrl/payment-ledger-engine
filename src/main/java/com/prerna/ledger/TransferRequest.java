package com.prerna.ledger;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record TransferRequest(
        @NotNull Long fromAccountId,
        @NotNull Long toAccountId,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amount) {
}
