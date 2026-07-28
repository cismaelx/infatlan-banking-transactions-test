package com.infatlan.bankingtransactions.modules.accounts.service;


import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infatlan.bankingtransactions.modules.accounts.dto.AccountResponse;
import com.infatlan.bankingtransactions.modules.accounts.dto.CreateAccountRequest;
import com.infatlan.bankingtransactions.modules.accounts.dto.UpdateAccountRequest;
import com.infatlan.bankingtransactions.modules.accounts.entity.Account;
import com.infatlan.bankingtransactions.modules.accounts.enums.AccountCurrency;
import com.infatlan.bankingtransactions.modules.accounts.repository.AccountRepository;
import com.infatlan.bankingtransactions.modules.customers.entity.Customer;
import com.infatlan.bankingtransactions.modules.customers.repository.CustomerRepository;
import com.infatlan.bankingtransactions.shared.exception.BusinessException;
import com.infatlan.bankingtransactions.shared.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {
	
	private final AccountRepository accountRepository;
	private final CustomerRepository customerRepository;

	@Transactional
	public AccountResponse createAccount(CreateAccountRequest request) {

		String accountNumber = request.accountNumber().trim();

		if(accountRepository.existsByAccountNumber(accountNumber)) {
			throw new BusinessException(
					"Ya existe una cuenta con el numero: " + accountNumber + "."
			);
		}

		Customer customer = customerRepository
				.findById(request.customerId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Cliente con ID: " + request.customerId() + " no encontrado"
				));

		if(!Boolean.TRUE.equals(customer.getActive()))
			throw new BusinessException("No se puede crear una cuenta para un cliente inactivo");

		Account account = Account
				.builder()
				.accountNumber(accountNumber)
				.customer(customer)
				.accountType(request.accountType())
				.balance(BigDecimal.ZERO)
				.currency(AccountCurrency.HNL)
				.description(normalizeOptionalText(request.description()))
				.active(true)
				.build();

		Account savedAccount = accountRepository.save(account);

		return mapToAccountResponse(savedAccount);
	}

	@Transactional(readOnly = true)
	public List<AccountResponse> getAllAccounts() {
		return accountRepository
				.findAllByOrderByCreatedAtDesc()
				.stream()
				.map(this::mapToAccountResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public AccountResponse getAccountById(Long id) {
		Account account = accountRepository
				.findByIdWithCustomer(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Cuenta con ID: " + id + " no encontrada"
				));

		return mapToAccountResponse(account);
	}

	@Transactional(readOnly = true)
	public List<AccountResponse> getAccountsByCustomerId(Long customerId) {
		if(!customerRepository.existsById(customerId)) {
			throw new ResourceNotFoundException(
					"Cliente con ID: " + customerId + " no encontrado"
			);
		}

		return accountRepository
				.findAllByCustomer_IdOrderByCreatedAtDesc(customerId)
				.stream()
				.map(this::mapToAccountResponse)
				.toList();
	}

	@Transactional
	public AccountResponse updateAccount(
			Long id,
			UpdateAccountRequest request
	) {
		Account account = accountRepository				
				.findByIdWithCustomer(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Cuenta con ID: " + id + " no encontrada"
				));

		account.setAccountType(request.accountType());
		account.setDescription(normalizeOptionalText(request.description()));

		Account updatedAccount = accountRepository.save(account);

		return mapToAccountResponse(updatedAccount);
	}

	@Transactional
	public void deactivateAccount(Long id) {
		Account account = accountRepository
				.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Cuenta con ID: " + id + " no encontrada"
				));

		if(!Boolean.TRUE.equals(account.getActive()))
			throw new BusinessException("La cuenta ya se encuentra inactiva");

		if(account.getBalance().compareTo(BigDecimal.ZERO) > 0)
			throw new BusinessException("No se puede desactivar una cuenta con saldo disponible");

		account.setActive(false);
		
		accountRepository.save(account);
	}

	private AccountResponse mapToAccountResponse(Account account) {
		return new AccountResponse(
				account.getId(),
				account.getAccountNumber(),

				account.getCustomer().getId(),
				account.getCustomer().getCode(),
				account.getCustomer().getFullName(),

				account.getAccountType(),
				account.getBalance(),
				account.getCurrency(),
				account.getDescription(),
				account.getActive(),

				account.getCreatedAt(),
				account.getUpdatedAt()
		);
	}

	private String normalizeOptionalText(String value) {
		if(value == null)
			return null;

		String normalizedValue = value.trim();

		return normalizedValue.isEmpty() ? null : normalizedValue;
	}

}