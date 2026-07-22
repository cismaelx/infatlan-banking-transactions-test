package com.infatlan.bankingtransactions.modules.accounts.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infatlan.bankingtransactions.modules.accounts.dto.AccountResponse;
import com.infatlan.bankingtransactions.modules.accounts.service.AccountService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/banking-transactions/accounts")
@RequiredArgsConstructor
public class AccountController {
	
	private final AccountService accountsService;
	
	@GetMapping
	public ResponseEntity<List<AccountResponse>> getAllActiveAccounts() {
		List<AccountResponse> products = accountsService.getAllActiveAccounts();
		return ResponseEntity
				.ok(products);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<AccountResponse> getActiveAccountById(
			@PathVariable Long id
	) {
		AccountResponse product = accountsService.getActiveAccountById(id);
		return ResponseEntity
				.ok(product);
	}
	
}