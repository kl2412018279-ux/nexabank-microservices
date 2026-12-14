package dev.nexabank.ledger.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record JournalRequest(
        @NotBlank String reference,
        String description,
        @NotEmpty @Size(min = 2) List<@Valid PostingRequest> postings
) {
    public record PostingRequest(
            @NotBlank String accountNumber,
            @NotNull BigDecimal debit,
            @NotNull BigDecimal credit
    ) {}
}