package dev.nexabank.ledger.service;

import dev.nexabank.ledger.dto.JournalRequest;
import dev.nexabank.ledger.entity.IdempotencyRecord;
import dev.nexabank.ledger.repository.IdempotencyRecordRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
public class IdempotencyService {

    public record Result(UUID journalId, boolean replayed) {}

    private final IdempotencyRecordRepository repository;
    private final JournalPostingService journalPostingService;

    public IdempotencyService(
            IdempotencyRecordRepository repository,
            JournalPostingService journalPostingService) {
        this.repository = repository;
        this.journalPostingService = journalPostingService;
    }

    // Journal posting and idempotency record commit together, or not at all
    @Transactional
    public Result post(String key, JournalRequest request) {

        String hash = RequestHasher.hash(request);

        Optional<IdempotencyRecord> existing = repository.findByIdempotencyKey(key);
        if (existing.isPresent()) {
            return replay(existing.get(), hash);
        }

        UUID journalId = journalPostingService.postJournal(request);

        repository.saveAndFlush(new IdempotencyRecord(key, hash, journalId));

        return new Result(journalId, false);
    }

    // Used after a concurrent request with the same key won the race
    @Transactional(readOnly = true)
    public Result findCompleted(String key, JournalRequest request) {

        IdempotencyRecord record = repository.findByIdempotencyKey(key)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Request with this idempotency key is in progress or conflicts"
                ));

        return replay(record, RequestHasher.hash(request));
    }

    private Result replay(IdempotencyRecord record, String hash) {
        if (!record.getRequestHash().equals(hash)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Idempotency key reused with a different request"
            );
        }
        return new Result(record.getJournalId(), true);
    }
}
