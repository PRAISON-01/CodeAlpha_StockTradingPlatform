package com.codealpha.trading.repository;

import com.codealpha.trading.exception.PersistenceException;
import com.codealpha.trading.model.Stock;
import com.codealpha.trading.repository.impl.FileStockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

class FileStockRepositoryTest {

    @TempDir
    Path tempDir;

    private FileStockRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileStockRepository(tempDir.resolve("stocks.csv"));
    }

    @Test
    void testThat_savedStockCanBeFoundByTicker() {
        Stock stock = new Stock("AAPL", "Apple Inc.", new BigDecimal("189.50"), new BigDecimal("189.50"));
        repository.save(stock);

        Optional<Stock> found = repository.findByTicker("AAPL");
        assertThat(found).isPresent();
        assertThat(found.get().getCompanyName()).isEqualTo("Apple Inc.");
    }

    @Test
    void testThat_tickerLookupIsCaseInsensitive() {
        repository.save(new Stock("MSFT", "Microsoft", new BigDecimal("415.00"), new BigDecimal("415.00")));

        Optional<Stock> found = repository.findByTicker("msft");
        assertThat(found).isPresent();
    }

    @Test
    void testThat_findByTickerReturnsEmptyWhenNotFound() {
        Optional<Stock> found = repository.findByTicker("FAKE");
        assertThat(found).isEmpty();
    }

    @Test
    void testThat_existsByTickerReturnsTrueForSavedStock() {
        repository.save(new Stock("TSLA", "Tesla", new BigDecimal("245.00"), new BigDecimal("245.00")));
        assertThat(repository.existsByTicker("TSLA")).isTrue();
    }

    @Test
    void testThat_updatedStockPriceIsPersisted() {
        Stock stock = new Stock("NVDA", "NVIDIA", new BigDecimal("875.00"), new BigDecimal("875.00"));
        repository.save(stock);

        stock.setCurrentPrice(new BigDecimal("900.00"));
        repository.update(stock);

        Optional<Stock> found = repository.findByTicker("NVDA");
        assertThat(found).isPresent();
        assertThat(found.get().getCurrentPrice()).isEqualByComparingTo("900.00");
    }

    @Test
    void testThat_findAllReturnsAllSavedStocks() {
        repository.save(new Stock("AAPL", "Apple", new BigDecimal("189.00"), new BigDecimal("189.00")));
        repository.save(new Stock("MSFT", "Microsoft", new BigDecimal("415.00"), new BigDecimal("415.00")));
        repository.save(new Stock("GOOGL", "Alphabet", new BigDecimal("175.00"), new BigDecimal("175.00")));

        List<Stock> all = repository.findAll();
        assertThat(all).hasSize(3);
    }

    @Test
    void testThat_updateFailsForNonExistentStock() {
        Stock stock = new Stock("FAKE", "Fake Corp", new BigDecimal("10.00"), new BigDecimal("10.00"));
        assertThatThrownBy(() -> repository.update(stock))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void testThat_malformedStockRecordThrowsPersistenceException() throws Exception {
        Path file = tempDir.resolve("stocks.csv");
        java.nio.file.Files.writeString(file, "ONLY,THREE,FIELDS\n");
        FileStockRepository badRepo = new FileStockRepository(file);

        assertThatThrownBy(badRepo::findAll)
                .isInstanceOf(PersistenceException.class)
                .hasMessageContaining("Malformed");
    }
}
