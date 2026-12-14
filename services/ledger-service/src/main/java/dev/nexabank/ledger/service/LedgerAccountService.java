package dev.nexabank.ledger.service;

import dev.nexabank.ledger.entity.LedgerAccount;
import dev.nexabank.ledger.repository.LedgerAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LedgerAccountService {

    private final LedgerAccountRepository repository;

    public LedgerAccountService(LedgerAccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public LedgerAccount createAccount(String accountNumber, String currency) {

        if (repository.existsByAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Account number already exists");
        }

        LedgerAccount account = new LedgerAccount(accountNumber, currency);

        return repository.save(account);
    }

    @Transactional(readOnly = true)
    public LedgerAccount getAccount(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }
}