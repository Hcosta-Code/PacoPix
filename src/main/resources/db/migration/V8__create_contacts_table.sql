CREATE TABLE contacts (
                          id BIGSERIAL PRIMARY KEY,
                          account_id BIGINT NOT NULL,
                          name VARCHAR(150) NOT NULL,
                          pix_key_value VARCHAR(255) NOT NULL,
                          pix_key_type VARCHAR(30) NOT NULL,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT fk_contacts_account FOREIGN KEY (account_id) REFERENCES accounts(id)
);