package com.transactionservice.service;

import com.transactionservice.domain.Account;
import com.transactionservice.repository.TransactionRepo;
import com.transactionservice.domain.Transaction;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TransactionServiceImpl implements TransactionService {
    private TransactionRepo transactionRepository;

    private RestTemplate restTemplate;

    @Autowired
    public TransactionServiceImpl(TransactionRepo transactionRepository, @Lazy RestTemplate restTemplate) {
        this.transactionRepository = transactionRepository;
        this.restTemplate = restTemplate;
    }

    @Bean
    @LoadBalanced
    RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Override
    @Transactional
    public Transaction processTransaction(Transaction transaction) throws Exception {
        // 1. Validate accounts
        Account source = restTemplate.exchange("http://account-service/accounts?iban="+ transaction.getSourceAccountIban(), HttpMethod.GET,null,Account.class ).getBody();
        Account target = restTemplate.exchange("http://account-service/accounts?iban="+ transaction.getTargetAccountIban(), HttpMethod.GET,null,Account.class ).getBody();

        // 2. Check balance
        if (transaction.getAmount() > source.getBalance()) {
            throw new Exception("Insuffisant Fund Exception!");
        }

        // 3. Update balances (distributed transaction)
        source.setBalance(source.getBalance()-transaction.getAmount());
        target.setBalance(source.getBalance()+transaction.getAmount());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Account> request = new HttpEntity<>(source, headers);
        restTemplate.exchange("http://account-service/accounts", HttpMethod.PUT, request, Account.class);

        HttpEntity<Account> requestTarget = new HttpEntity<>(target, headers);
        restTemplate.exchange("http://account-service/accounts", HttpMethod.PUT, requestTarget, Account.class);

        // 4. record transaction
        return transactionRepository.save(transaction);
    }

    @Override
    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found!"));
    }

    @Override
    public Iterable<Transaction> getTransactionBySourceAccountIban(String sourceAccountIban) {
        return transactionRepository.findTransactionBySourceAccountIban(sourceAccountIban);
    }

    @Override
    public Iterable<Transaction> getTransactionByTargetAccountIban(String targetAccountIban) {
        return transactionRepository.findTransactionByTargetAccountIban(targetAccountIban);
    }
}
