package com.codealpha.trading.repository.impl;

import com.codealpha.trading.exception.PersistenceException;
import com.codealpha.trading.model.Stock;
import com.codealpha.trading.repository.StockRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FileStockRepository implements StockRepository {

    private static final String DELIMITER = ",";
    private final Path filePath;

    public FileStockRepository(Path filePath) {
        this.filePath = filePath;
        initFile();
    }

    private void initFile() {
        try {
            if (!Files.exists(filePath)) {
                Files.createDirectories(filePath.getParent());
                Files.createFile(filePath);
            }
        } catch (IOException e) {
            throw new PersistenceException("Failed to initialize stocks file: " + filePath, e);
        }
    }

    @Override
    public void save(Stock stock) {
        String line = serialize(stock);
        try {
            Files.writeString(filePath, line + System.lineSeparator(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new PersistenceException("Failed to save stock: " + stock.getTicker(), e);
        }
    }

    @Override
    public void update(Stock stock) {
        List<Stock> all = findAll();
        List<String> lines = new ArrayList<>();
        boolean found = false;
        for (Stock s : all) {
            if (s.getTicker().equals(stock.getTicker())) {
                lines.add(serialize(stock));
                found = true;
            } else {
                lines.add(serialize(s));
            }
        }
        if (!found) {
            throw new PersistenceException("Cannot update stock that does not exist: " + stock.getTicker());
        }
        writeAll(lines);
    }

    @Override
    public Optional<Stock> findByTicker(String ticker) {
        return findAll().stream()
                .filter(s -> s.getTicker().equalsIgnoreCase(ticker))
                .findFirst();
    }

    @Override
    public List<Stock> findAll() {
        try {
            List<String> lines = Files.readAllLines(filePath);
            List<Stock> stocks = new ArrayList<>();
            for (String line : lines) {
                if (line.isBlank()) continue;
                stocks.add(deserialize(line));
            }
            return stocks;
        } catch (IOException e) {
            throw new PersistenceException("Failed to read stocks file", e);
        }
    }

    @Override
    public boolean existsByTicker(String ticker) {
        return findByTicker(ticker).isPresent();
    }

    private void writeAll(List<String> lines) {
        try {
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                sb.append(line).append(System.lineSeparator());
            }
            Files.writeString(filePath, sb.toString(), StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new PersistenceException("Failed to write stocks file", e);
        }
    }

    private String serialize(Stock stock) {
        return String.join(DELIMITER,
                stock.getTicker(),
                stock.getCompanyName(),
                stock.getCurrentPrice().toPlainString(),
                stock.getOpeningPrice().toPlainString());
    }

    private Stock deserialize(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 4) {
            throw new PersistenceException("Malformed stock record: " + line);
        }
        return new Stock(
                parts[0].trim(),
                parts[1].trim(),
                new BigDecimal(parts[2].trim()),
                new BigDecimal(parts[3].trim()));
    }
}
