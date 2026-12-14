package dev.nexabank.ledger.service;

import dev.nexabank.ledger.dto.JournalRequest;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class RequestHasher {

    private RequestHasher() {
    }

    // Stable fingerprint so 500, 500.0 and 500.00 hash the same
    public static String hash(JournalRequest request) {

        StringBuilder canonical = new StringBuilder()
                .append(request.reference()).append('|')
                .append(request.description() == null ? "" : request.description());

        for (JournalRequest.PostingRequest posting : request.postings()) {
            canonical.append('|')
                    .append(posting.accountNumber()).append(':')
                    .append(normalize(posting.debit())).append(':')
                    .append(normalize(posting.credit()));
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(
                    canonical.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static String normalize(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
