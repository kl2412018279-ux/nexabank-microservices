package dev.nexabank.ledger.repository;

import dev.nexabank.ledger.entity.LedgerPosting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LedgerPostingRepository
        extends JpaRepository<LedgerPosting, UUID> {

    List<LedgerPosting> findByAccount_Id(UUID accountId);

    List<LedgerPosting> findByJournalEntry_Id(UUID journalEntryId);
}