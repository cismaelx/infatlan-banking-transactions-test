package com.infatlan.bankingtransactions.modules.customers.controller;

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

import com.infatlan.bankingtransactions.modules.customers.dto.CreateCustomerRequest;
import com.infatlan.bankingtransactions.modules.customers.dto.CustomerResponse;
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
		CustomerResponse response = customerService.createCustomer(request);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(response);
	}
	
	@GetMapping
	public List<CustomerResponse> getCustomersList(
			@RequestParam(required = false) String search
	) {
		return customerService.getCustomersList(search);
	}
	
	@GetMapping("/{id}")
	public CustomerResponse getCustomer(
			@PathVariable Long id
	) {
		return customerService.getCustomer(id);
	}
	
	@PatchMapping("/{id}/deactivate")
	public CustomerResponse deactivateCustomer(
			@PathVariable Long id
	) {
		return customerService.deactivateCustomer(id);
	}

}