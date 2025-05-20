package com.accountservice.services;

import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.Random;

@Service
public class IbanGeneratorService {

    private static final String COUNTRY_CODE = "DE";
    private static final String BANK_CODE = "12345678"; // 8-stellige Bankleitzahl
    private static final int ACCOUNT_NUMBER_LENGTH = 10;

    public String generateIban() {
        String accountNumber = generateAccountNumber();
        String bbann = BANK_CODE + padAccountNumber(accountNumber) + "131400"; // 131400 ist deutsche Prüfsumme

        String checksum = calculateChecksum(bbann);

        return COUNTRY_CODE + checksum + BANK_CODE + padAccountNumber(accountNumber);
    }

    public String generateAccountNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ACCOUNT_NUMBER_LENGTH; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String padAccountNumber(String accountNumber) {
        return String.format("%1$" + ACCOUNT_NUMBER_LENGTH + "s", accountNumber).replace(' ', '0');
    }

    private String calculateChecksum(String bbann) {
        String numericIban = bbann + "131400"; // DE wird zu 1314
        BigInteger numeric = new BigInteger(numericIban);
        int checksum = 98 - (numeric.mod(BigInteger.valueOf(97)).intValue());
        return String.format("%02d", checksum);
    }
}
