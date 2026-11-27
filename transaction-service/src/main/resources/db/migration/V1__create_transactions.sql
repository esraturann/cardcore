CREATE TABLE transactions (
                              id BIGSERIAL PRIMARY KEY,
                              event_id VARCHAR(64) NOT NULL UNIQUE,
                              masked_number VARCHAR(19) NOT NULL,
                              amount NUMERIC(19,2) NOT NULL,
                              status VARCHAR(20) NOT NULL,
                              created_at TIMESTAMP WITH TIME ZONE NOT NULL
);