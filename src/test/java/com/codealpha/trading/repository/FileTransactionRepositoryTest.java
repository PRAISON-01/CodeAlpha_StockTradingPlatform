package com.codealpha.trading.repository;

import com.codealpha.trading.exception.PersistenceException;
import com.codealpha.trading.model.Transaction;
import com.codealpha.trading.model.TransactionStatus;
import com.codealpha.trading.model.TransactionType;
import com.codealpha.trading.repository.impl.FileTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class FileTransactionRepositoryTest {

    @TempDir
    Path tempDir;

    private FileTransactionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileTransactionRepository(tempDir.resolve("transactions.csv"));
    }

    private Transaction buildTransaction(String id, String userId, TransactionType type) {
        return new Transaction(id, userId, "AAPL", type, 5,
                new BigDecimal("150.00"), new BigDecimal("750.00"),
                LocalDateTime.of(2026, 11, 14, 10, 0, 0),
                TransactionStatus.COMPLETED);
    }

    @Test
    void testThat_savedTransactionIsPersistedAndRetrievable() {
        Transaction t = buildTransaction("TXN-001", "u1", TransactionType.BUY);
        repository.save(t);

        List<Transaction> all = repository.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getTransactionId()).isEqualTo("TXN-001");
    }

    @Test
    void testThat_findByUserIdReturnsOnlyThatUsersTransactions() {
        repository.save(buildTransaction("TXN-001", "u1", TransactionType.BUY));
        repository.save(buildTransaction("TXN-002", "u1", TransactionType.SELL));
        repository.save(buildTransaction("TXN-003", "u2", TransactionType.BUY));

        List<Transaction> u1Transactions = repository.findByUserId("u1");
        assertThat(u1Transactions).hasSize(2);
    }

    @Test
    void testThat_findByUserIdReturnsEmptyListWhenNoTransactions() {
        List<Transaction> result = repository.findByUserId("nobody");
        assertThat(result).isEmpty();
    }

    @Test
    void testThat_transactionFieldsAreCorrectlyRoundTripped() {
        Transaction t = buildTransaction("TXN-ABC", "u1", TransactionType.BUY);
        repository.save(t);

        Transaction loaded = repository.findAll().get(0);
        assertThat(loaded.getUserId()).isEqualTo("u1");
        assertThat(loaded.getTicker()).isEqualTo("AAPL");
        assertThat(loaded.getType()).isEqualTo(TransactionType.BUY);
        assertThat(loaded.getQuantity()).isEqualTo(5);
        assertThat(loaded.getPricePerShare()).isEqualByComparingTo("150.00");
        assertThat(loaded.getTotalValue()).isEqualByComparingTo("750.00");
        assertThat(loaded.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
    }

    @Test
    void testThat_malformedTransactionRecordThrowsPersistenceException() throws Exception {
        Path file = tempDir.resolve("transactions.csv");
        java.nio.file.Files.writeString(file, "bad,record,only,four,fields\n");
        FileTransactionRepository badRepo = new FileTransactionRepository(file);

        assertThatThrownBy(badRepo::findAll)
                .isInstanceOf(PersistenceException.class)
                .hasMessageContaining("Malformed");
    }
}
