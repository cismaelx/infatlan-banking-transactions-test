package com.infatlan.bankingtransactions.modules.accountrequests.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infatlan.bankingtransactions.modules.accountrequests.dto.ApproveAccountRequestRequest;
import com.infatlan.bankingtransactions.modules.accountrequests.dto.CreateAccountRequestRequest;
import com.infatlan.bankingtransactions.modules.accountrequests.dto.AccountRequestResponse;
import com.infatlan.bankingtransactions.modules.accountrequests.dto.RejectAccountRequestRequest;
import com.infatlan.bankingtransactions.modules.accountrequests.enums.AccountStatus;
import com.infatlan.bankingtransactions.modules.accountrequests.service.AccountRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/banking-transactions/account-requests")
@RequiredArgsConstructor
public class AccountRequestsController {
	
	private final AccountRequestService service;
	
	@PostMapping
	public ResponseEntity<AccountRequestResponse> createAccountRequest(
			@Valid @RequestBody CreateAccountRequestRequest request
	) {
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(service.createAccountRequest(request));
	}
	
	@GetMapping
	public ResponseEntity<List<AccountRequestResponse>> getAccountRequestsList(
			@RequestParam(required = false) String search,
			@RequestParam(required = false) AccountStatus status
	) {
		return ResponseEntity.ok(
				service.getAccountRequestsList(search, status)
		);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<AccountRequestResponse> getAccountRequest(
			@PathVariable Long id
	) {
		return ResponseEntity.ok(
				service.getAccountRequest(id)
		);
	}
	
	@GetMapping("/customer/{customerID}")
	public ResponseEntity<List<AccountRequestResponse>> getAccountRequestsByCustomer(
			@PathVariable Long customerID			
	) {
		return ResponseEntity.ok(
				service.getAccountRequestsByCustomer(customerID)
		);
	}
	
	@PatchMapping("/{id}/approve")
	public ResponseEntity<AccountRequestResponse> approveAccountRequest(
			@PathVariable Long id,
			@Valid @RequestBody(required = false) ApproveAccountRequestRequest request
	) {
		return ResponseEntity.ok(
				service.approveAccountRequest(id, request)
		);
	}
	
	@PatchMapping("/{id}/reject")
	public ResponseEntity<AccountRequestResponse> rejectAccountRequest(
			@PathVariable Long id,
			@Valid @RequestBody RejectAccountRequestRequest request
	) {
		return ResponseEntity.ok(
				service.rejectAccountRequest(id, request)
		);
	}

}