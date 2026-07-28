package com.infatlan.bankingtransactions.modules.customers.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infatlan.bankingtransactions.modules.customers.dto.CreateCustomerRequest;
import com.infatlan.bankingtransactions.modules.customers.dto.CustomerResponse;
import com.infatlan.bankingtransactions.modules.customers.entity.Customer;
import com.infatlan.bankingtransactions.modules.customers.repository.CustomerRepository;
import com.infatlan.bankingtransactions.shared.exception.DuplicateResourceException;
import com.infatlan.bankingtransactions.shared.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {
	
	private final CustomerRepository repository;
	
	@Transactional
	public CustomerResponse createCustomer(CreateCustomerRequest request) {
		String code = request.code().trim().toUpperCase(Locale.ROOT);
		String identityNumber = request.identityNumber().trim();
		
		if(repository.existsByCode(code))
			throw new DuplicateResourceException("Ya existe un cliente con codigo: " + code);
		
		if(repository.existsByIdentityNumber(identityNumber))
			throw new DuplicateResourceException("Ya existe un cliente con identidad: " + identityNumber);
		
		Customer customer = Customer.builder()
				.code(code)
				.identityNumber(identityNumber)
				.fullName(request.fullName().trim())
				.phoneNumber(request.phoneNumber().trim())
				.email(request.email().trim())
				.address(request.address().trim())
				.registrationDate(LocalDateTime.now())
				.active(true)
				.build();
		
		Customer savedCustomer = repository.save(customer);
		
		return mapToCustomerResponse(savedCustomer);
	}
	
	public List<CustomerResponse> getCustomersList(String search) {
		List<Customer> customers = repository
				.findBySearch(normalizeOptional(search));
		return customers.stream()
				.map(this::mapToCustomerResponse)
				.toList();
	}
	
	public CustomerResponse getCustomer(Long customerID) {
		Customer customer = findEntityByID(customerID);
		return mapToCustomerResponse(customer);
	}
	
	@Transactional
	public CustomerResponse deactivateCustomer(Long customerID) {
		Customer customer = findEntityByID(customerID);
		customer.setActive(false);
		Customer updatedCustomer = repository.save(customer);
		return mapToCustomerResponse(updatedCustomer);
	}
	
	public Customer findActiveEntityById(Long id) {
	    return repository
	    		.findByIdAndActiveTrue(id)
	    		.orElseThrow(() -> new ResourceNotFoundException(	    				
	    				"No se encontró un cliente activo con ID: " + id
	    		));
	}
	
	private Customer findEntityByID(Long customerID) {
		return repository
				.findById(customerID)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Cliente con ID: " + customerID + ", no encontrado o inactivo"
				));
	}
	
	private String normalizeOptional(String value) {
		if(value == null || value.isBlank())
			return null;
		return value.trim();
	}
	
	private CustomerResponse mapToCustomerResponse(Customer customer) {
		return new CustomerResponse(
				customer.getId(),
				customer.getCode(),
				customer.getIdentityNumber(),
				customer.getFullName(),
				customer.getPhoneNumber(),
				customer.getEmail(),
				customer.getAddress(),
				customer.getRegistrationDate(),
				customer.getActive()
		);
	}

}
