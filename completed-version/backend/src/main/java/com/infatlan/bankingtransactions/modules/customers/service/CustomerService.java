package com.infatlan.bankingtransactions.modules.customers.service;


import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infatlan.bankingtransactions.modules.customers.dto.CreateCustomerRequest;
import com.infatlan.bankingtransactions.modules.customers.dto.CustomerResponse;
import com.infatlan.bankingtransactions.modules.customers.dto.UpdateCustomerRequest;
import com.infatlan.bankingtransactions.modules.customers.entity.Customer;
import com.infatlan.bankingtransactions.modules.customers.repository.CustomerRepository;
import com.infatlan.bankingtransactions.shared.exception.BusinessException;
import com.infatlan.bankingtransactions.shared.exception.DuplicateResourceException;
import com.infatlan.bankingtransactions.shared.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {
	
	private final CustomerRepository customerRepository;

	@Transactional
	public CustomerResponse createCustomer(CreateCustomerRequest request) {
		String code = request.code().trim().toUpperCase(Locale.ROOT);
		String identityNumber = request.identityNumber().trim();

		if(customerRepository.existsByCode(code))
			throw new DuplicateResourceException("Ya existe un cliente con el código: " + code);

		if(customerRepository.existsByIdentityNumber(identityNumber))
			throw new DuplicateResourceException("Ya existe un cliente con la identidad: " + identityNumber);

		Customer customer = Customer
				.builder()
				.code(code)
				.identityNumber(identityNumber)
				.fullName(request.fullName().trim())
				.phoneNumber(normalizeOptionalText(request.phoneNumber()))
				.email(normalizeOptionalText(request.email()))
				.address(normalizeOptionalText(request.address()))
				.active(true)
				.build();

		Customer savedCustomer = customerRepository.save(customer);

		return mapToCustomerResponse(savedCustomer);
	}

	@Transactional(readOnly = true)
	public List<CustomerResponse> getCustomers(String search) {
		return customerRepository
				.findBySearch(normalizeOptionalText(search))
				.stream()
				.map(this::mapToCustomerResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<CustomerResponse> getActiveCustomers() {
		return customerRepository
				.findAllByActiveTrueOrderByFullNameAsc()
				.stream()
				.map(this::mapToCustomerResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public CustomerResponse getCustomerById(Long id) {
		return mapToCustomerResponse(findEntityById(id));
	}

	@Transactional
	public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
		Customer customer = findEntityById(id);

		String identityNumber = request.identityNumber().trim();

		if(customerRepository.existsByIdentityNumberAndIdNot(identityNumber, id))
			throw new DuplicateResourceException("Ya existe otro cliente con la identidad: "+ identityNumber);

		customer.setIdentityNumber(identityNumber);
		customer.setFullName(request.fullName().trim());
		customer.setPhoneNumber(normalizeOptionalText(request.phoneNumber()));
		customer.setEmail(normalizeOptionalText(request.email()));
		customer.setAddress(normalizeOptionalText(request.address()));

		Customer updatedCustomer = customerRepository.save(customer);

		return mapToCustomerResponse(updatedCustomer);
	}

	@Transactional
	public void deactivateCustomer(Long id) {
		Customer customer = findEntityById(id);

		if(!Boolean.TRUE.equals(customer.getActive()))
			throw new BusinessException("El cliente ya se encuentra inactivo");

		customer.setActive(false);

		customerRepository.save(customer);
	}

	@Transactional(readOnly = true)
	public Customer findActiveEntityById(Long id) {
		return customerRepository
				.findByIdAndActiveTrue(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"No se encontro un cliente activo con ID: " + id
				));
	}

	private Customer findEntityById(Long id) {
		return customerRepository
				.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Cliente con ID: " + id + " no encontrado"
				));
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
				customer.getActive(),
				customer.getCreatedAt(),
				customer.getUpdatedAt()
		);
	}

	private String normalizeOptionalText(String value) {
		if(value == null)
			return null;

		String normalizedValue = value.trim();

		return normalizedValue.isEmpty() ? null	: normalizedValue;
	}

}