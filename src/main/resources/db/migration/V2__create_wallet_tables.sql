CREATE TABLE wallet_schema.accounts
(
    id      BIGSERIAL PRIMARY KEY,
    user_id BIGINT         NOT NULL UNIQUE,
    balance NUMERIC(19, 2) NOT NULL,
    version BIGINT         NOT NULL
);

CREATE TABLE wallet_schema.transactions
(
    id           BIGSERIAL PRIMARY KEY,
    account_id   BIGINT         NOT NULL,
    type         VARCHAR(50)    NOT NULL,
    amount       NUMERIC(19, 2) NOT NULL,
    reference_id VARCHAR(100),
    created_at   TIMESTAMP      NOT NULL,

    CONSTRAINT fk_transaction_account
        FOREIGN KEY (account_id)
            REFERENCES wallet_schema.accounts (id)
            ON DELETE CASCADE
);

CREATE INDEX idx_transactions_account
    ON wallet_schema.transactions (account_id);

CREATE INDEX idx_transactions_reference
    ON wallet_schema.transactions (reference_id);

