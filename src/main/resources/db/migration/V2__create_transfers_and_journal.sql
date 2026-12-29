CREATE TABLE transfers (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_account_id BIGINT        NOT NULL REFERENCES accounts(id),
    to_account_id   BIGINT        NOT NULL REFERENCES accounts(id),
    amount          NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    currency        VARCHAR(3)    NOT NULL,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CHECK (from_account_id <> to_account_id)
);

CREATE TABLE journal_entries (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transfer_id BIGINT        NOT NULL REFERENCES transfers(id),
    account_id  BIGINT        NOT NULL REFERENCES accounts(id),
    amount      NUMERIC(19,2) NOT NULL CHECK (amount <> 0),
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    UNIQUE (transfer_id, account_id)
);

CREATE FUNCTION forbid_journal_change() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'journal_entries is append-only';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER journal_append_only
    BEFORE UPDATE OR DELETE ON journal_entries
    FOR EACH ROW EXECUTE FUNCTION forbid_journal_change();