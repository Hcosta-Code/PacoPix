CREATE TABLE pix_keys (
                          id BIGSERIAL PRIMARY KEY,
                          key VARCHAR(255) NOT NULL UNIQUE,
                          type VARCHAR(20) NOT NULL,
                          account_id BIGINT NOT NULL,

                          CONSTRAINT fk_pix_key_account
                              FOREIGN KEY (account_id)
                                  REFERENCES accounts(id)
);