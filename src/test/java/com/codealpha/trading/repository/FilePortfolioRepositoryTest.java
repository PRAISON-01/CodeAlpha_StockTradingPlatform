package com.codealpha.trading.repository;

import com.codealpha.trading.exception.PersistenceException;
import com.codealpha.trading.model.PortfolioEntry;
import com.codealpha.trading.repository.impl.FilePortfolioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

class FilePortfolioRepositoryTest {

    @TempDir
    Path tempDir;

    private FilePortfolioRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FilePortfolioRepository(tempDir.resolve("portfolio.csv"));
    }

    @Test
    void testThat_savedEntryCanBeFoundByUserIdAndTicker() {
        PortfolioEntry entry = new PortfolioEntry("u1", "AAPL", 10, new BigDecimal("150.00"));
        repository.save(entry);

        Optional<PortfolioEntry> found = repository.findByUserIdAndTicker("u1", "AAPL");
        assertThat(found).isPresent();
        assertThat(found.get().getQuantity()).isEqualTo(10);
    }

    @Test
    void testThat_findByUserIdReturnsOnlyThatUsersEntries() {
        repository.save(new PortfolioEntry("u1", "AAPL", 5, new BigDecimal("150.00")));
        repository.save(new PortfolioEntry("u1", "MSFT", 3, new BigDecimal("400.00")));
        repository.save(new PortfolioEntry("u2", "TSLA", 2, new BigDecimal("240.00")));

        List<PortfolioEntry> u1Entries = repository.findByUserId("u1");
        assertThat(u1Entries).hasSize(2);
    }

    @Test
    void testThat_updatedQuantityIsPersisted() {
        PortfolioEntry entry = new PortfolioEntry("u1", "AAPL", 10, new BigDecimal("150.00"));
        repository.save(entry);

        entry.setQuantity(15);
        repository.update(entry);

        Optional<PortfolioEntry> found = repository.findByUserIdAndTicker("u1", "AAPL");
        assertThat(found).isPresent();
        assertThat(found.get().getQuantity()).isEqualTo(15);
    }

    @Test
    void testThat_deletedEntryCanNoLongerBeFound() {
        repository.save(new PortfolioEntry("u1", "AAPL", 5, new BigDecimal("150.00")));
        repository.delete("u1", "AAPL");

        Optional<PortfolioEntry> found = repository.findByUserIdAndTicker("u1", "AAPL");
        assertThat(found).isEmpty();
    }

    @Test
    void testThat_deleteDoesNotAffectOtherEntries() {
        repository.save(new PortfolioEntry("u1", "AAPL", 5, new BigDecimal("150.00")));
        repository.save(new PortfolioEntry("u1", "MSFT", 3, new BigDecimal("400.00")));
        repository.delete("u1", "AAPL");

        List<PortfolioEntry> remaining = repository.findByUserId("u1");
        assertThat(remaining).hasSize(1);
        assertThat(remaining.get(0).getTicker()).isEqualTo("MSFT");
    }

    @Test
    void testThat_updateFailsForNonExistentEntry() {
        PortfolioEntry entry = new PortfolioEntry("u99", "FAKE", 1, new BigDecimal("10.00"));
        assertThatThrownBy(() -> repository.update(entry))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void testThat_malformedPortfolioRecordThrowsPersistenceException() throws Exception {
        Path file = tempDir.resolve("portfolio.csv");
        java.nio.file.Files.writeString(file, "u1,AAPL,notanumber\n");
        FilePortfolioRepository badRepo = new FilePortfolioRepository(file);

        assertThatThrownBy(() -> badRepo.findByUserId("u1"))
                .isInstanceOf(PersistenceException.class);
    }
}
