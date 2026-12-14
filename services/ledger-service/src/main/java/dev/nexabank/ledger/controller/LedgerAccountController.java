package dev.nexabank.ledger.controller;

import dev.nexabank.ledger.entity.LedgerAccount;
import dev.nexabank.ledger.service.LedgerAccountService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class LedgerAccountController {

    private final LedgerAccountService service;

    public LedgerAccountController(LedgerAccountService service) {
        this.service = service;
    }

    // Create a new ledger account
    @PostMapping
    public ResponseEntity<LedgerAccount> createAccount(
            @RequestBody Map<String, String> request) {

        LedgerAccount account = service.createAccount(
                request.get("accountNumber"),
                request.get("currency")
        );

        return ResponseEntity.ok(account);
    }

    // Retrieve an existing ledger account by UUID
    @GetMapping("/{id}")
    public ResponseEntity<LedgerAccount> getAccount(
            @PathVariable("id") UUID id) {

        return ResponseEntity.ok(service.getAccount(id));
    }
}