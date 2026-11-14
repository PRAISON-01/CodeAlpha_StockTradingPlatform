package com.codealpha.trading.repository.impl;

import com.codealpha.trading.exception.PersistenceException;
import com.codealpha.trading.model.PortfolioEntry;
import com.codealpha.trading.repository.PortfolioRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FilePortfolioRepository implements PortfolioRepository {

    private static final String DELIMITER = ",";
    private final Path filePath;

    public FilePortfolioRepository(Path filePath) {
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
            throw new PersistenceException("Failed to initialize portfolio file: " + filePath, e);
        }
    }

    @Override
    public void save(PortfolioEntry entry) {
        String line = serialize(entry);
        try {
            Files.writeString(filePath, line + System.lineSeparator(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new PersistenceException("Failed to save portfolio entry: " + entry.getUserId() + "/" + entry.getTicker(), e);
        }
    }

    @Override
    public void update(PortfolioEntry entry) {
        List<PortfolioEntry> all = findAll();
        List<String> lines = new ArrayList<>();
        boolean found = false;
        for (PortfolioEntry e : all) {
            if (e.getUserId().equals(entry.getUserId()) && e.getTicker().equals(entry.getTicker())) {
                lines.add(serialize(entry));
                found = true;
            } else {
                lines.add(serialize(e));
            }
        }
        if (!found) {
            throw new PersistenceException("Cannot update portfolio entry that does not exist: "
                    + entry.getUserId() + "/" + entry.getTicker());
        }
        writeAll(lines);
    }

    @Override
    public Optional<PortfolioEntry> findByUserIdAndTicker(String userId, String ticker) {
        return findAll().stream()
                .filter(e -> e.getUserId().equals(userId) && e.getTicker().equalsIgnoreCase(ticker))
                .findFirst();
    }

    @Override
    public List<PortfolioEntry> findByUserId(String userId) {
        List<PortfolioEntry> result = new ArrayList<>();
        for (PortfolioEntry e : findAll()) {
            if (e.getUserId().equals(userId)) {
                result.add(e);
            }
        }
        return result;
    }

    @Override
    public void delete(String userId, String ticker) {
        List<PortfolioEntry> all = findAll();
        List<String> lines = new ArrayList<>();
        for (PortfolioEntry e : all) {
            if (!(e.getUserId().equals(userId) && e.getTicker().equalsIgnoreCase(ticker))) {
                lines.add(serialize(e));
            }
        }
        writeAll(lines);
    }

    private List<PortfolioEntry> findAll() {
        try {
            List<String> lines = Files.readAllLines(filePath);
            List<PortfolioEntry> entries = new ArrayList<>();
            for (String line : lines) {
                if (line.isBlank()) continue;
                entries.add(deserialize(line));
            }
            return entries;
        } catch (IOException e) {
            throw new PersistenceException("Failed to read portfolio file", e);
        }
    }

    private void writeAll(List<String> lines) {
        try {
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                sb.append(line).append(System.lineSeparator());
            }
            Files.writeString(filePath, sb.toString(), StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new PersistenceException("Failed to write portfolio file", e);
        }
    }

    private String serialize(PortfolioEntry entry) {
        return String.join(DELIMITER,
                entry.getUserId(),
                entry.getTicker(),
                String.valueOf(entry.getQuantity()),
                entry.getAverageCostBasis().toPlainString());
    }

    private PortfolioEntry deserialize(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 4) {
            throw new PersistenceException("Malformed portfolio record: " + line);
        }
        return new PortfolioEntry(
                parts[0].trim(),
                parts[1].trim(),
                Integer.parseInt(parts[2].trim()),
                new BigDecimal(parts[3].trim()));
    }
}
