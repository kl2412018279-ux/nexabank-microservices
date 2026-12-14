package dev.nexabank.ledger.integration;

import dev.nexabank.ledger.dto.JournalRequest;
import dev.nexabank.ledger.entity.LedgerAccount;
import dev.nexabank.ledger.repository.JournalEntryRepository;
import dev.nexabank.ledger.repository.LedgerAccountRepository;
import dev.nexabank.ledger.repository.LedgerPostingRepository;
import dev.nexabank.ledger.service.JournalPostingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class LedgerIntegrationTest {

    // Isolated PostgreSQL container for integration testing
    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("nexabank_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private LedgerAccountRepository accountRepository;

    @Autowired
    private JournalEntryRepository journalRepository;

    @Autowired
    private LedgerPostingRepository postingRepository;

    @Autowired
    private JournalPostingService journalService;

    private String accountA;
    private String accountB;

    // Prepare fresh test accounts before each test
    @BeforeEach
    void setup() {

        postingRepository.deleteAll();
        journalRepository.deleteAll();
        accountRepository.deleteAll();

        accountA = "TEST-A-"
                + UUID.randomUUID().toString().substring(0, 8);

        accountB = "TEST-B-"
                + UUID.randomUUID().toString().substring(0, 8);

        accountRepository.save(
                new LedgerAccount(accountA, "MYR")
        );

        accountRepository.save(
                new LedgerAccount(accountB, "MYR")
        );
    }

    // Test 1: Balanced journal should be saved
    @Test
    void shouldPostBalancedJournal() {

        JournalRequest request = createRequest(
                "TXN-001",
                "500.00",
                "500.00"
        );

        UUID journalId = journalService.postJournal(request);

        assertNotNull(journalId);
        assertEquals(1, journalRepository.count());
        assertEquals(2, postingRepository.count());
    }

    // Test 2: Duplicate reference should be rejected
    @Test
    void shouldRejectDuplicateReference() {

        JournalRequest request = createRequest(
                "TXN-002",
                "500.00",
                "500.00"
        );

        journalService.postJournal(request);

        assertThrows(
                Exception.class,
                () -> journalService.postJournal(request)
        );

        assertEquals(1, journalRepository.count());
        assertEquals(2, postingRepository.count());
    }

    // Test 3: Unbalanced journal should be rejected
    @Test
    void shouldRejectUnbalancedJournal() {

        JournalRequest request = createRequest(
                "TXN-003",
                "500.00",
                "400.00"
        );

        assertThrows(
                Exception.class,
                () -> journalService.postJournal(request)
        );

        assertEquals(0, journalRepository.count());
        assertEquals(0, postingRepository.count());
    }

    // Test 4: Concurrent duplicate journal submissions
    @Test
    void shouldPreventConcurrentDuplicateJournals() throws Exception {

        String reference = "CONCURRENT-" + UUID.randomUUID();

        JournalRequest request = createRequest(
                reference,
                "500.00",
                "500.00"
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {

            Callable<Boolean> task = () -> {

                ready.countDown();

                if (!start.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Timed out waiting to start"
                    );
                }

                try {
                    journalService.postJournal(request);
                    return true;

                } catch (Exception exception) {
                    return false;
                }
            };

            Future<Boolean> first = executor.submit(task);
            Future<Boolean> second = executor.submit(task);

            assertTrue(
                    ready.await(10, TimeUnit.SECONDS),
                    "Both workers must be ready"
            );

            // Release both threads simultaneously
            start.countDown();

            boolean firstSucceeded =
                    first.get(30, TimeUnit.SECONDS);

            boolean secondSucceeded =
                    second.get(30, TimeUnit.SECONDS);

            long successCount =
                    (firstSucceeded ? 1 : 0)
                    + (secondSucceeded ? 1 : 0);

            assertEquals(
                    1,
                    successCount,
                    "Exactly one concurrent request should succeed"
            );

            assertEquals(
                    1,
                    journalRepository.count(),
                    "Only one journal should exist"
            );

            assertEquals(
                    2,
                    postingRepository.count(),
                    "Only two postings should exist"
            );

        } finally {

            start.countDown();

            executor.shutdownNow();
        }
    }

    // Helper method to generate journal requests
    private JournalRequest createRequest(
            String reference,
            String debit,
            String credit) {

        return new JournalRequest(
                reference,
                "Integration test",
                List.of(
                        new JournalRequest.PostingRequest(
                                accountA,
                                new BigDecimal(debit),
                                BigDecimal.ZERO
                        ),
                        new JournalRequest.PostingRequest(
                                accountB,
                                BigDecimal.ZERO,
                                new BigDecimal(credit)
                        )
                )
        );
    }
}