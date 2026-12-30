package com.prerna.ledger;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/accounts")
public class AccountController {

	private final AccountRepository accounts;
	private final JdbcTemplate jdbc;

	public AccountController(AccountRepository accounts, JdbcTemplate jdbc) {
	    this.accounts = accounts;
	    this.jdbc = jdbc;
	}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Account create(@Valid @RequestBody CreateAccountRequest request) {
        return accounts.save(new Account(request.ownerName(), request.currency()));
    }
    @GetMapping("/{id}/transactions")
    public List<Map<String, Object>> statement(@PathVariable Long id,
            @RequestParam(defaultValue = "0") int page) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page cannot be negative");
        }
        if (!accounts.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
        }
        return jdbc.queryForList(
                "SELECT transfer_id AS \"transferId\", amount, created_at AS \"createdAt\" "
                        + "FROM journal_entries WHERE account_id = ? "
                        + "ORDER BY id DESC LIMIT 10 OFFSET ?",
                id, page * 10L);
    }
}
