package dev.nexabank.ledger.service;

import dev.nexabank.ledger.dto.JournalRequest;
import dev.nexabank.ledger.dto.JournalResponse;
import dev.nexabank.ledger.entity.JournalEntry;
import dev.nexabank.ledger.entity.LedgerAccount;
import dev.nexabank.ledger.entity.LedgerPosting;
import dev.nexabank.ledger.repository.JournalEntryRepository;
import dev.nexabank.ledger.repository.LedgerAccountRepository;
import dev.nexabank.ledger.repository.LedgerPostingRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class JournalPostingService {

    private final LedgerAccountRepository accountRepository;
    private final JournalEntryRepository journalRepository;
    private final LedgerPostingRepository postingRepository;

    public JournalPostingService(
            LedgerAccountRepository accountRepository,
            JournalEntryRepository journalRepository,
            LedgerPostingRepository postingRepository) {

        this.accountRepository = accountRepository;
        this.journalRepository = journalRepository;
        this.postingRepository = postingRepository;
    }

    // Create a new double-entry journal
    @Transactional
    public UUID postJournal(JournalRequest request) {

        // Prevent duplicate journal references
        if (journalRepository.existsByReference(request.reference())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Duplicate journal reference"
            );
        }

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        String currency = null;

        List<LedgerAccount> accounts = new ArrayList<>();

        // Validate each posting
        for (JournalRequest.PostingRequest posting : request.postings()) {

            LedgerAccount account = accountRepository
                    .findByAccountNumber(posting.accountNumber())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Account not found: " + posting.accountNumber()
                    ));

            // Ensure all accounts use the same currency
            if (currency == null) {
                currency = account.getCurrency();
            } else if (!currency.equals(account.getCurrency())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Currency mismatch"
                );
            }

            BigDecimal debit = posting.debit();
            BigDecimal credit = posting.credit();

            // Reject negative amounts
            if (debit.signum() < 0 || credit.signum() < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Negative amounts are not allowed"
                );
            }

            // Each posting must contain either debit or credit
            if ((debit.signum() > 0 && credit.signum() > 0)
                    || (debit.signum() == 0 && credit.signum() == 0)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Each posting must contain either debit or credit"
                );
            }

            // Validate decimal precision
            if (debit.scale() > 2 || credit.scale() > 2) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Amounts cannot exceed two decimal places"
                );
            }

            totalDebit = totalDebit.add(debit);
            totalCredit = totalCredit.add(credit);

            accounts.add(account);
        }

        // Ensure journal is balanced
        if (totalDebit.signum() <= 0
                || totalDebit.compareTo(totalCredit) != 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Journal is not balanced"
            );
        }

        // Save journal header
        JournalEntry journal = journalRepository.save(
                new JournalEntry(
                        request.reference(),
                        request.description()
                )
        );

        // Save debit and credit postings
        for (int i = 0; i < request.postings().size(); i++) {

            JournalRequest.PostingRequest posting =
                    request.postings().get(i);

            postingRepository.save(
                    new LedgerPosting(
                            journal,
                            accounts.get(i),
                            posting.debit(),
                            posting.credit()
                    )
            );
        }

        return journal.getId();
    }

    // Retrieve an existing journal and its postings
    @Transactional(readOnly = true)
    public JournalResponse getJournal(UUID journalId) {

        JournalEntry journal = journalRepository.findById(journalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Journal not found"
                ));

        List<JournalResponse.PostingResponse> postings =
                postingRepository.findByJournalEntry_Id(journalId)
                        .stream()
                        .map(posting -> new JournalResponse.PostingResponse(
                                posting.getAccount().getAccountNumber(),
                                posting.getDebit(),
                                posting.getCredit()
                        ))
                        .toList();

        return new JournalResponse(
                journal.getId(),
                journal.getReference(),
                journal.getDescription(),
                postings
        );
    }
}