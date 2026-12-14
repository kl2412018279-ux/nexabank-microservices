package dev.nexabank.ledger.controller;

import dev.nexabank.ledger.dto.JournalRequest;
import dev.nexabank.ledger.dto.JournalResponse;
import dev.nexabank.ledger.service.IdempotencyService;
import dev.nexabank.ledger.service.JournalPostingService;

import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/journals")
public class JournalController {

    private final JournalPostingService journalService;
    private final IdempotencyService idempotencyService;

    public JournalController(
            JournalPostingService journalService,
            IdempotencyService idempotencyService) {
        this.journalService = journalService;
        this.idempotencyService = idempotencyService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> postJournal(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody JournalRequest request) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            UUID journalId = journalService.postJournal(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("journalId", journalId, "replayed", false));
        }

        if (idempotencyKey.length() > 100) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Idempotency-Key must be 100 characters or fewer"));
        }

        IdempotencyService.Result result;
        try {
            result = idempotencyService.post(idempotencyKey, request);
        } catch (DataIntegrityViolationException raceLost) {
            result = idempotencyService.findCompleted(idempotencyKey, request);
        }

        HttpStatus status = result.replayed() ? HttpStatus.OK : HttpStatus.CREATED;

        return ResponseEntity.status(status)
                .body(Map.of(
                        "journalId", result.journalId(),
                        "replayed", result.replayed()
                ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JournalResponse> getJournal(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(journalService.getJournal(id));
    }
}
