ALTER TABLE accounts ADD COLUMN owner_username VARCHAR(50);
UPDATE accounts SET owner_username = lower(owner_name);