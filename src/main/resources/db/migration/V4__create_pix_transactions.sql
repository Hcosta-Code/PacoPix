CREATE TABLE pix_transactions (
    id BIGSERIAL PRIMARY KEY,

    amount NUMERIC(19, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,

    source_account_id BIGINT NOT NULL,
    destination_account_id BIGINT NOT NULL,

    CONSTRAINT fk_transaction_source
        FOREIGN KEY (source_account_id)
            REFERENCES accounts(id),

    CONSTRAINT fk_transaction_destination
        FOREIGN KEY (destination_account_id)
            REFERENCES accounts(id)
);