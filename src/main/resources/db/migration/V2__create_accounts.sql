CREATE TABLE accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    balance NUMERIC(19, 2) NOT NULL DEFAULT 0,
    user_id BIGINT NOT NULL,

    CONSTRAINT fk_account_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
);