CREATE TABLE accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    balance NUMERIC(19, 2) NOT NULL DEFAULT 0,
    user_id BIGINT NOT NULL,
    transaction_pin_hash VARCHAR(255) NOT NULL,

    CONSTRAINT fk_account_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
);