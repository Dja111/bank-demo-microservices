package com.transactionservice.service;

import com.transactionservice.domain.Transaction;
import org.springframework.data.repository.CrudRepository;

public interface TransactionService {
    Transaction processTransaction( Transaction transaction) throws Exception;

    Transaction getTransactionById(Long id);

    Iterable<Transaction> getTransactionBySourceAccountIban(String sourceAccountIban);

    Iterable<Transaction> getTransactionByTargetAccountIban(String targetAccountIban);
}
