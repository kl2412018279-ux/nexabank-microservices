package dev.nexabank.ledger.controller;

import dev.nexabank.ledger.dto.JournalRequest;
import dev.nexabank.ledger.dto.JournalResponse;
import dev.nexabank.ledger.service.JournalPostingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/journals")
public class JournalController {

    private final JournalPostingService service;

    public JournalController(JournalPostingService service) {
        this.service = service;
    }

    // POST: Create a new double-entry journal
    @PostMapping
    public ResponseEntity<Map<String, UUID>> postJournal(
            @Valid @RequestBody JournalRequest request) {

        UUID journalId = service.postJournal(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("journalId", journalId));
    }

    // GET: Retrieve journal details by UUID
    @GetMapping("/{id}")
    public ResponseEntity<JournalResponse> getJournal(
            @PathVariable("id") UUID id) {

        JournalResponse journal = service.getJournal(id);

        return ResponseEntity.ok(journal);
    }
}