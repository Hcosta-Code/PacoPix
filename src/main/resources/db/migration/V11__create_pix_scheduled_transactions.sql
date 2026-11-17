CREATE TABLE pix_scheduled_transactions (
    id BIGSERIAL PRIMARY KEY,
    amount NUMERIC(19, 2) NOT NULL,
    description VARCHAR(255),
    scheduled_date_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    executed_at TIMESTAMP,
    status VARCHAR(20) NOT NULL,
    failure_reason VARCHAR(255),
    destination_key VARCHAR(255) NOT NULL,
    source_account_id BIGINT NOT NULL,
    destination_account_id BIGINT,
    pix_transaction_id BIGINT,

    CONSTRAINT fk_scheduled_source_account
        FOREIGN KEY (source_account_id)
            REFERENCES accounts(id),

    CONSTRAINT fk_scheduled_destination_account
        FOREIGN KEY (destination_account_id)
            REFERENCES accounts(id),

    CONSTRAINT fk_scheduled_pix_transaction
        FOREIGN KEY (pix_transaction_id)
            REFERENCES pix_transactions(id)
);

CREATE INDEX idx_scheduled_status_datetime ON pix_scheduled_transactions (status, scheduled_date_time);
