package com.prerna.ledger;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class TransferService {

    private final AccountRepository accounts;
    private final JdbcTemplate jdbc;

    public TransferService(AccountRepository accounts, JdbcTemplate jdbc) {
        this.accounts = accounts;
        this.jdbc = jdbc;
    }

    @Transactional
    public Long transferOnce(String key, TransferRequest r) {
        if (key.isBlank() || key.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bad key");
        }
        int claimed = jdbc.update(
                "INSERT INTO idempotency_keys (idem_key) VALUES (?) ON CONFLICT DO NOTHING", key);
        if (claimed == 0) {
            return replay(key, r);
        }
        Long id = transfer(r);
        jdbc.update("UPDATE idempotency_keys SET transfer_id = ? WHERE idem_key = ?", id, key);
        return id;
    }

    private Long replay(String key, TransferRequest r) {
        List<Long> ids = jdbc.queryForList(
                "SELECT t.id FROM idempotency_keys k JOIN transfers t ON t.id = k.transfer_id "
                        + "WHERE k.idem_key = ? AND t.from_account_id = ? "
                        + "AND t.to_account_id = ? AND t.amount = ?",
                Long.class, key, r.fromAccountId(), r.toAccountId(), r.amount());
        if (ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "Key already used for a different payment");
        }
        return ids.get(0);
    }
    
    
    private Long transfer(TransferRequest r) {
        Long a = r.fromAccountId();
        Long b = r.toAccountId();
        if (a.equals(b)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Same account");
        }

        Account first = lock(Math.min(a, b));
        Account second = lock(Math.max(a, b));
        Account from = first.getId().equals(a) ? first : second;
        Account to = from == first ? second : first;

        if (!from.getCurrency().equals(to.getCurrency())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Currency mismatch");
        }
        if (!from.canPay(r.amount())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Insufficient balance");
        }

        Long transferId = jdbc.queryForObject(
                "INSERT INTO transfers (from_account_id, to_account_id, amount, currency) "
                        + "VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, a, b, r.amount(), from.getCurrency());

        String entry = "INSERT INTO journal_entries (transfer_id, account_id, amount) VALUES (?, ?, ?)";
        jdbc.update(entry, transferId, a, r.amount().negate());
        jdbc.update(entry, transferId, b, r.amount());

        from.addToBalance(r.amount().negate());
        to.addToBalance(r.amount());
        return transferId;
    }

    private Account lock(Long id) {
        return accounts.findByIdForUpdate(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }
}