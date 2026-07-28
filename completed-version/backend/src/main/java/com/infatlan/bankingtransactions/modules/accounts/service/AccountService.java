package com.infatlan.bankingtransactions.modules.accounts.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infatlan.bankingtransactions.modules.accounts.dto.AccountResponse;
import com.infatlan.bankingtransactions.modules.accounts.entity.Account;
import com.infatlan.bankingtransactions.modules.accounts.repository.AccountRepository;
import com.infatlan.bankingtransactions.shared.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {
	
	private final AccountRepository repository;
	
	public List<AccountResponse> getAllActiveAccounts() {
		return repository
				.findAllByActiveTrueOrderByNameAsc()
				.stream()
				.map(this::mapToProductResponse)
				.toList();
	}
	
	public Account findActiveEntityById(Long accountID) {
		return repository
				.findByIdAndActiveTrue(accountID)
				.orElseThrow(() -> new ResourceNotFoundException(
						"No se encontro una cuenta activa con ID: " + accountID
				));
	}
	
	public AccountResponse getActiveAccountById(Long accountID) {
		Account product = repository
				.findByIdAndActiveTrue(accountID)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Cuenta con ID: " + accountID + ", no encontrada o inactiva"
				));
		return mapToProductResponse(product);
	}
	
	private AccountResponse mapToProductResponse(Account product) {
		return new AccountResponse(
				product.getId(),
				product.getCode(),
				product.getAmmount(),
				product.getRegistrationDate(),
				product.getName(),
				product.getDescription(),
				product.getActive()
		);
	}

}
