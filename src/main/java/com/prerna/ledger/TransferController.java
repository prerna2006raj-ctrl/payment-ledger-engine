package com.prerna.ledger;

import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> create(@RequestHeader("Idempotency-Key") String key,
            @Valid @RequestBody TransferRequest request) {
        return Map.of("transferId", service.transferOnce(key, request));
    }
}
