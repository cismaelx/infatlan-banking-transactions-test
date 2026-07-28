package com.infatlan.bankingtransactions.modules.accountrequests.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infatlan.bankingtransactions.modules.administrators.entity.Administrator;
import com.infatlan.bankingtransactions.modules.administrators.service.AdministratorService;
import com.infatlan.bankingtransactions.modules.customers.entity.Customer;
import com.infatlan.bankingtransactions.modules.customers.service.CustomerService;
import com.infatlan.bankingtransactions.modules.accountrequests.dto.ApproveAccountRequestRequest;
import com.infatlan.bankingtransactions.modules.accountrequests.dto.CreateAccountRequestRequest;
import com.infatlan.bankingtransactions.modules.accountrequests.dto.AccountRequestResponse;
import com.infatlan.bankingtransactions.modules.accountrequests.dto.RejectAccountRequestRequest;
import com.infatlan.bankingtransactions.modules.accountrequests.entity.AccountRequest;
import com.infatlan.bankingtransactions.modules.accountrequests.enums.AccountStatus;
import com.infatlan.bankingtransactions.modules.accountrequests.repository.AccountRequestRepository;
import com.infatlan.bankingtransactions.modules.accounts.entity.Account;
import com.infatlan.bankingtransactions.modules.accounts.service.AccountService;
import com.infatlan.bankingtransactions.shared.exception.BusinessException;
import com.infatlan.bankingtransactions.shared.exception.DuplicateResourceException;
import com.infatlan.bankingtransactions.shared.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountRequestService {
	
	private final AccountRequestRepository repository;
	private final CustomerService customerService;
	private final AccountService accountService;
	private final AdministratorService administratorService;
	
	@Transactional
	public AccountRequestResponse createAccountRequest(CreateAccountRequestRequest request) {
		String code = request.code().trim().toUpperCase(Locale.ROOT);
		
		if(repository.existsByCode(code))
			throw new DuplicateResourceException("Ya existe una solicitud de cuenta con codigo: " + code);
		
		Customer customer = customerService.findActiveEntityById(request.customerID());
		Account account = accountService.findActiveEntityById(request.accountID());
		Administrator administrator = administratorService.getDefaultAdministrator();
		
		LocalDateTime now = LocalDateTime.now();
		
		AccountRequest accountRequest = AccountRequest.builder()
				.code(code)
				.requestDate(now)
				.status(AccountStatus.PENDING)
				.observations(normalizeOptional(request.observations()))
				.updatedAt(now)
				.registeredBy(administrator)
				.customer(customer)
				.account(account)
				.build();
		
		AccountRequest savedAccountRequest = repository.save(accountRequest);
		
		return mapToAccountRequestResponse(savedAccountRequest);
	}
	
	public List<AccountRequestResponse> getAccountRequestsList(String search, AccountStatus status) {
		return repository
				.findAllBySearchAndStatus(normalizeOptional(search), status)
				.stream()
				.map(this::mapToAccountRequestResponse)
				.toList();
	}
	
	public AccountRequestResponse getAccountRequest(Long productRequestID) {
		return mapToAccountRequestResponse(findEntityById(productRequestID));
	}
	
	public List<AccountRequestResponse> getAccountRequestsByCustomer(Long customerID) {
		customerService.findActiveEntityById(customerID);
		return repository
				.findAllByCustomerIdOrderByRequestDateDesc(customerID)
				.stream()
				.map(this::mapToAccountRequestResponse)
				.toList();
	}
	
	@Transactional
	public AccountRequestResponse approveAccountRequest(Long accountRequestID, ApproveAccountRequestRequest request) {
		AccountRequest accountRequest = findEntityById(accountRequestID);
		validatePendingStatus(accountRequest);
		
		accountRequest.setStatus(AccountStatus.APPROVED);
		accountRequest.setObservations(normalizeOptional(request.approvalReason()));
		accountRequest.setUpdatedAt(LocalDateTime.now());
		
		AccountRequest updatedAccountRequest = repository.save(accountRequest);
		
		return mapToAccountRequestResponse(updatedAccountRequest);
	}
	
	@Transactional
	public AccountRequestResponse rejectAccountRequest(Long accountRequestID, RejectAccountRequestRequest request) {
		AccountRequest accountRequest = findEntityById(accountRequestID);
		validatePendingStatus(accountRequest);
		
		accountRequest.setStatus(AccountStatus.REJECTED);
		accountRequest.setObservations(normalizeOptional(request.rejectionReason()));
		accountRequest.setUpdatedAt(LocalDateTime.now());
		
		AccountRequest updatedAccountRequest = repository.save(accountRequest);
		
		return mapToAccountRequestResponse(updatedAccountRequest);
	}
	
	private AccountRequest findEntityById(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"No se encontró la solicitud de la cuenta con id: " + id
				));
	}
	
	private void validatePendingStatus(AccountRequest productRequest) {
		if(productRequest.getStatus() != AccountStatus.PENDING)
			throw new BusinessException("Solo las solicitudes con estado PENDIENTE pueden cambiar de estado");
	}
	
	private String normalizeOptional(String value) {
		if(value == null || value.isBlank())
			return null;
		return value.trim();
	}
	
	private AccountRequestResponse mapToAccountRequestResponse(AccountRequest productRequest) {
		return new AccountRequestResponse(
				productRequest.getId(),
				productRequest.getCode(),
				productRequest.getRequestDate(),
				productRequest.getStatus(),
				productRequest.getObservations(),
				productRequest.getUpdatedAt(),
				
				productRequest.getRegisteredBy().getId(),
				productRequest.getRegisteredBy().getName(),
				
				productRequest.getCustomer().getId(),
				productRequest.getCustomer().getCode(),
				productRequest.getCustomer().getFullName(),
				productRequest.getCustomer().getIdentityNumber(),
				
				productRequest.getAccount().getId(),
				productRequest.getAccount().getCode(),
				productRequest.getAccount().getName()
		);
	}

}