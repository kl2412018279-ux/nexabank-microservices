package dev.nexabank.ledger.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record JournalResponse(
        UUID journalId,
        String reference,
        String description,
        List<PostingResponse> postings
) {
    public record PostingResponse(
            String accountNumber,
            BigDecimal debit,
            BigDecimal credit
    ) {}
}