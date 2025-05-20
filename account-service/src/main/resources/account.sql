DROP TABLE accounts;

CREATE TABLE accounts (
                          id SERIAL PRIMARY KEY,
                          iban VARCHAR(22) UNIQUE NOT NULL,
                          bic VARCHAR(11) NOT NULL,
                          account_number VARCHAR(20) UNIQUE NOT NULL,
                          balance DOUBLE PRECISION NOT NULL DEFAULT 0.0,
                          user_id INTEGER NOT NULL -- Reference to user in user-service
);