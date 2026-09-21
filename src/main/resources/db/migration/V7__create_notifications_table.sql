CREATE TABLE notifications (
                               id BIGSERIAL PRIMARY KEY,
                               message TEXT NOT NULL,
                               created_at TIMESTAMP NOT NULL,
                               account_id BIGINT,
                               CONSTRAINT fk_notifications_account FOREIGN KEY (account_id) REFERENCES accounts(id)
);