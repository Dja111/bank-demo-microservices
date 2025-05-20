CREATE TABLE transactions (
                              id SERIAL PRIMARY KEY,
                              amount DOUBLE PRECISION NOT NULL,
                              reference TEXT,
                              timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              source_account_iban VARCHAR(22) NOT NULL,  -- Reference to account in account-service
                              target_account_iban VARCHAR(22) NOT NULL  -- Reference to account in account-service
);