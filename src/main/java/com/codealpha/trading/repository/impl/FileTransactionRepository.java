package com.codealpha.trading.repository.impl;

import com.codealpha.trading.exception.PersistenceException;
import com.codealpha.trading.model.Transaction;
import com.codealpha.trading.model.TransactionStatus;
import com.codealpha.trading.model.TransactionType;
import com.codealpha.trading.repository.TransactionRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FileTransactionRepository implements TransactionRepository {

    private static final String DELIMITER = ",";
    private final Path filePath;

    public FileTransactionRepository(Path filePath) {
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
            throw new PersistenceException("Failed to initialize transactions file: " + filePath, e);
        }
    }

    @Override
    public void save(Transaction transaction) {
        String line = serialize(transaction);
        try {
            Files.writeString(filePath, line + System.lineSeparator(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new PersistenceException("Failed to save transaction: " + transaction.getTransactionId(), e);
        }
    }

    @Override
    public List<Transaction> findByUserId(String userId) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : findAll()) {
            if (t.getUserId().equals(userId)) {
                result.add(t);
            }
        }
        return result;
    }

    @Override
    public List<Transaction> findAll() {
        try {
            List<String> lines = Files.readAllLines(filePath);
            List<Transaction> transactions = new ArrayList<>();
            for (String line : lines) {
                if (line.isBlank()) continue;
                transactions.add(deserialize(line));
            }
            return transactions;
        } catch (IOException e) {
            throw new PersistenceException("Failed to read transactions file", e);
        }
    }

    private String serialize(Transaction t) {
        return String.join(DELIMITER,
                t.getTransactionId(),
                t.getUserId(),
                t.getTicker(),
                t.getType().name(),
                String.valueOf(t.getQuantity()),
                t.getPricePerShare().toPlainString(),
                t.getTotalValue().toPlainString(),
                t.getTimestamp().toString(),
                t.getStatus().name());
    }

    private Transaction deserialize(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 9) {
            throw new PersistenceException("Malformed transaction record: " + line);
        }
        return new Transaction(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                TransactionType.valueOf(parts[3].trim()),
                Integer.parseInt(parts[4].trim()),
                new BigDecimal(parts[5].trim()),
                new BigDecimal(parts[6].trim()),
                LocalDateTime.parse(parts[7].trim()),
                TransactionStatus.valueOf(parts[8].trim()));
    }
}
