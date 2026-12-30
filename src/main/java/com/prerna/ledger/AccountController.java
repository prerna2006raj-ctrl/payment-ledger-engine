package com.prerna.ledger;

import java.security.Principal;
import java.util.*;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountRepository accounts;
    private final JdbcTemplate jdbc;
    private final AccountGuard guard;

    public AccountController(AccountRepository accounts, JdbcTemplate jdbc, AccountGuard guard) {
        this.accounts = accounts;
        this.jdbc = jdbc;
        this.guard = guard;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Account create(@Valid @RequestBody CreateAccountRequest request, Principal principal) {
        Account account = new Account(request.ownerName(), request.currency());
        account.assignOwner(principal.getName());
        return accounts.save(account);
    }

    @GetMapping("/{id}/transactions")
    public List<Map<String, Object>> statement(@PathVariable Long id,
            Principal principal,
            @RequestParam(defaultValue = "0") int page) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page cannot be negative");
        }
        guard.requireOwner(id, principal.getName());
        return jdbc.queryForList(
                "SELECT transfer_id AS \"transferId\", amount, created_at AS \"createdAt\" "
                        + "FROM journal_entries WHERE account_id = ? "
                        + "ORDER BY id DESC LIMIT 10 OFFSET ?",
                id, page * 10L);
    }
}