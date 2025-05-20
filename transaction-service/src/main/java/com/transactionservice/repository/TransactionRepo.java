package com.transactionservice.repository;

import com.transactionservice.domain.Transaction;
import org.springframework.data.repository.CrudRepository;

public interface TransactionRepo extends CrudRepository<Transaction, Long> {
    Iterable<Transaction> findTransactionBySourceAccountIban(String sourceAccountIban);

    Iterable<Transaction> findTransactionByTargetAccountIban(String targetAccountIban);
}
