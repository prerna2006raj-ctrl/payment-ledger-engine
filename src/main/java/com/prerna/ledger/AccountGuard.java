package com.prerna.ledger;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AccountGuard {

    private final JdbcTemplate jdbc;

    public AccountGuard(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void requireOwner(Long accountId, String username) {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM accounts WHERE id = ? AND owner_username = ?",
                Integer.class, accountId, username);
        if (count == 0) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your account");
        }
    }
}
