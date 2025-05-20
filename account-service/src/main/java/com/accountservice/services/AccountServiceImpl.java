package com.accountservice.services;

import com.accountservice.domain.Account;
import com.accountservice.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class AccountServiceImpl implements AccountService {

    private AccountRepository accountRepository;

    private IbanGeneratorService ibanGeneratorService;


    @Autowired
    AccountServiceImpl(AccountRepository accountRepository, IbanGeneratorService ibanGeneratorService) {
        this.accountRepository = accountRepository;
        this.ibanGeneratorService = ibanGeneratorService;
    }

    @Override
    @Transactional
    public Account createAccount(Long userId) {
        String accountNumber;
        String iban;

        // Generiere eindeutige Kontonummer und IBAN
        do {
            accountNumber = ibanGeneratorService.generateAccountNumber();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        do {
            iban = ibanGeneratorService.generateIban();
        } while (accountRepository.existsByIban(iban));

        Account account = new Account();
        account.setIban(iban);
        account.setBic("DEMOBICXXX");
        account.setAccountNumber(accountNumber);
        account.setBalance(0.0);
        account.setUserId(userId);

        return accountRepository.save(account);
    }

    @Override
    public Account getAccountById(Long id) {
        return accountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found!"));
    }

    @Override
    public Account getAccountByUserId(Long userId) {
        return accountRepository.findAccountByUserId(userId);
    }

    @Override
    public Account getAccountByIban(String iban) {
        return accountRepository.findAccountByIban(iban);
    }

    @Override
    @Transactional
    public Account updateAccount(Account account) {
        return accountRepository.save(account);
    }
}
