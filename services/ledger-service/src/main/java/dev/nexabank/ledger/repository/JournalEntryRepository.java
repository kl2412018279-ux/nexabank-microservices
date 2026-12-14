package dev.nexabank.ledger.repository;

import dev.nexabank.ledger.entity.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JournalEntryRepository
        extends JpaRepository<JournalEntry, UUID> {

    Optional<JournalEntry> findByReference(String reference);

    boolean existsByReference(String reference);
}