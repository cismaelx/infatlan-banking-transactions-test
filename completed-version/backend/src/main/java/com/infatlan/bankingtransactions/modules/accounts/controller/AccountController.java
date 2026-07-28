package com.infatlan.bankingtransactions.modules.accounts.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infatlan.bankingtransactions.modules.accounts.dto.AccountResponse;
import com.infatlan.bankingtransactions.modules.accounts.dto.CreateAccountRequest;
import com.infatlan.bankingtransactions.modules.accounts.dto.UpdateAccountRequest;
import com.infatlan.bankingtransactions.modules.accounts.service.AccountService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/banking-transactions/accounts")
@RequiredArgsConstructor
public class AccountController {
	
	private final AccountService accountService;

	@PostMapping
	public ResponseEntity<AccountResponse> createAccount(
			@Valid @RequestBody CreateAccountRequest request
	) {
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(accountService.createAccount(request));
	}

	@GetMapping
	public ResponseEntity<List<AccountResponse>> getAllAccounts() {
		return ResponseEntity.ok(accountService.getAllAccounts());
	}

	@GetMapping("/{id}")
	public ResponseEntity<AccountResponse> getAccountById(
			@PathVariable Long id
	) {
		return ResponseEntity.ok(accountService.getAccountById(id));
	}

	@GetMapping("/customer/{customerId}")
	public ResponseEntity<List<AccountResponse>> getAccountsByCustomerId(
			@PathVariable Long customerId
	) {
		return ResponseEntity.ok(accountService.getAccountsByCustomerId(customerId));
	}

	@PutMapping("/{id}")
	public ResponseEntity<AccountResponse> updateAccount(
			@PathVariable Long id,
			@Valid @RequestBody UpdateAccountRequest request
	) {
		return ResponseEntity.ok(accountService.updateAccount(id, request));
	}

	@PatchMapping("/{id}/deactivate")
	public ResponseEntity<Void> deactivateAccount(
			@PathVariable Long id
	) {
		accountService.deactivateAccount(id);
		return ResponseEntity.noContent().build();
	}
	
}