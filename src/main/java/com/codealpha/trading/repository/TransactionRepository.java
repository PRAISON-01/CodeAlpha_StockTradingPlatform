package com.codealpha.trading.repository;

import com.codealpha.trading.model.Transaction;

import java.util.List;

public interface TransactionRepository {

    void save(Transaction transaction);

    List<Transaction> findByUserId(String userId);

    List<Transaction> findAll();
}
