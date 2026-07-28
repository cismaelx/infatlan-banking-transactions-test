package com.infatlan.bankingtransactions.modules.customers.controller;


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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infatlan.bankingtransactions.modules.customers.dto.CreateCustomerRequest;
import com.infatlan.bankingtransactions.modules.customers.dto.CustomerResponse;
import com.infatlan.bankingtransactions.modules.customers.dto.UpdateCustomerRequest;
import com.infatlan.bankingtransactions.modules.customers.service.CustomerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/banking-transactions/customers")
@RequiredArgsConstructor
public class CustomerController {
	
	private final CustomerService customerService;

	@PostMapping
	public ResponseEntity<CustomerResponse> createCustomer(
			@Valid @RequestBody CreateCustomerRequest request
	) {
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(customerService.createCustomer(request));
	}

	@GetMapping
	public ResponseEntity<List<CustomerResponse>> getCustomers(
			@RequestParam(required = false) String search
	) {
		return ResponseEntity.ok(customerService.getCustomers(search));
	}

	@GetMapping("/active")
	public ResponseEntity<List<CustomerResponse>> getActiveCustomers() {
		return ResponseEntity.ok(customerService.getActiveCustomers());
	}

	@GetMapping("/{id}")
	public ResponseEntity<CustomerResponse> getCustomerById(
			@PathVariable Long id
	) {
		return ResponseEntity.ok(customerService.getCustomerById(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<CustomerResponse> updateCustomer(
			@PathVariable Long id,
			@Valid @RequestBody UpdateCustomerRequest request
	) {
		return ResponseEntity.ok(customerService.updateCustomer(id, request));
	}

	@PatchMapping("/{id}/deactivate")
	public ResponseEntity<Void> deactivateCustomer(
			@PathVariable Long id
	) {
		customerService.deactivateCustomer(id);
		return ResponseEntity.noContent().build();
	}

}