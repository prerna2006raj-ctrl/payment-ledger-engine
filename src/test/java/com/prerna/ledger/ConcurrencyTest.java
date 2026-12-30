package com.prerna.ledger;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class ConcurrencyTest {

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
    }

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired AccountRepository accounts;
    @Autowired TransferService service;
    @Autowired JdbcTemplate jdbc;

    @Test
    void fiveHundredIdenticalRequestsPayOnce() throws Exception {
        Long bank = accounts.save(new Account("Bank", "INR")).getId();
        Long asha = accounts.save(new Account("Asha", "INR")).getId();
        Long ravi = accounts.save(new Account("Ravi", "INR")).getId();
        jdbc.update("UPDATE accounts SET allow_negative = true WHERE id = ?", bank);
        service.transferOnce("fund", new TransferRequest(bank, asha, new BigDecimal("500")));

        TransferRequest pay = new TransferRequest(asha, ravi, new BigDecimal("100"));
        List<Callable<Long>> taps = Collections.nCopies(500, () -> service.transferOnce("pay-1", pay));

        Set<Long> receipts = new HashSet<>();
        ExecutorService pool = Executors.newFixedThreadPool(50);
        try {
            for (Future<Long> result : pool.invokeAll(taps)) {
                receipts.add(result.get());
            }
        } finally {
            pool.shutdown();
        }

        assertThat(receipts).hasSize(1);
        assertThat(balance(asha)).isEqualByComparingTo("400");
        assertThat(balance(ravi)).isEqualByComparingTo("100");
        assertThat(jdbc.queryForObject(
                "SELECT SUM(amount) FROM journal_entries", BigDecimal.class))
                .isEqualByComparingTo("0");
    }

    private BigDecimal balance(Long id) {
        return accounts.findById(id).orElseThrow().getBalance();
    }
}