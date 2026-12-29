CREATE TABLE accounts (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_name     VARCHAR(100)  NOT NULL,
    currency       VARCHAR(3)    NOT NULL,
    balance        NUMERIC(19,2) NOT NULL DEFAULT 0,
    allow_negative BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT balance_not_negative CHECK (allow_negative OR balance >= 0)
);