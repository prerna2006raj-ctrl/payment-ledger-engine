package com.prerna.ledger;

import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@RestController
@RequestMapping("/transfers")
public class TransferController {

	private final TransferService service;
	private final AccountGuard guard;

	public TransferController(TransferService service, AccountGuard guard) {
	    this.service = service;
	    this.guard = guard;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Long> create(@RequestHeader("Idempotency-Key") String key,
	        @Valid @RequestBody TransferRequest request, Principal principal) {
	    guard.requireOwner(request.fromAccountId(), principal.getName());
	    return Map.of("transferId", service.transferOnce(key, request));
	}
}
