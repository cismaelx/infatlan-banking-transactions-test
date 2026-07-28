package com.infatlan.bankingtransactions.modules.transactions.controller;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infatlan.bankingtransactions.modules.transactions.dto.BankTransactionResponse;
import com.infatlan.bankingtransactions.modules.transactions.dto.CreditRequest;
import com.infatlan.bankingtransactions.modules.transactions.dto.DebitRequest;
import com.infatlan.bankingtransactions.modules.transactions.dto.TransferRequest;
import com.infatlan.bankingtransactions.modules.transactions.service.BankTransactionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/banking-transactions/transactions")
@RequiredArgsConstructor
public class BankTransactionController {
	
	private final BankTransactionService transactionService;

	@PostMapping("/credit")
	public ResponseEntity<BankTransactionResponse> credit(
			@Valid @RequestBody CreditRequest request
	) {
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(transactionService.credit(request));
	}

	@PostMapping("/debit")
	public ResponseEntity<BankTransactionResponse> debit(
			@Valid @RequestBody DebitRequest request
	) {
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(transactionService.debit(request));
	}

	@PostMapping("/transfer")
	public ResponseEntity<BankTransactionResponse> transfer(
			@Valid @RequestBody TransferRequest request
	) {
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(transactionService.transfer(request));
	}

	@GetMapping
	public ResponseEntity<List<BankTransactionResponse>> getTransactions() {
		return ResponseEntity.ok(transactionService.getTransactions());
	}

	@GetMapping("/{id}")
	public ResponseEntity<BankTransactionResponse> getTransactionById(
			@PathVariable Long id
	) {
		return ResponseEntity.ok(transactionService.getTransactionById(id));
	}

	@GetMapping("/account/{accountId}")
	public ResponseEntity<List<BankTransactionResponse>> getTransactionsByAccountId(
			@PathVariable Long accountId
	) {
		return ResponseEntity.ok(transactionService.getTransactionsByAccountId(accountId));
	}

}