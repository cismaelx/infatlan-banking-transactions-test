package com.infatlan.bankingtransactions.modules.transactions.service;


import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infatlan.bankingtransactions.modules.accounts.entity.Account;
import com.infatlan.bankingtransactions.modules.accounts.repository.AccountRepository;
import com.infatlan.bankingtransactions.modules.administrators.entity.Administrator;
import com.infatlan.bankingtransactions.modules.administrators.service.AdministratorService;
import com.infatlan.bankingtransactions.modules.transactions.dto.BankTransactionResponse;
import com.infatlan.bankingtransactions.modules.transactions.dto.CreditRequest;
import com.infatlan.bankingtransactions.modules.transactions.dto.DebitRequest;
import com.infatlan.bankingtransactions.modules.transactions.dto.TransferRequest;
import com.infatlan.bankingtransactions.modules.transactions.entity.BankTransaction;
import com.infatlan.bankingtransactions.modules.transactions.enums.TransactionType;
import com.infatlan.bankingtransactions.modules.transactions.repository.BankTransactionRepository;
import com.infatlan.bankingtransactions.shared.exception.BusinessException;
import com.infatlan.bankingtransactions.shared.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BankTransactionService {
	
	private final AccountRepository accountRepository;
	private final BankTransactionRepository transactionRepository;

	private final AdministratorService administratorService;

	@Transactional
	public BankTransactionResponse credit(CreditRequest request) {
		Account account = findAccountForUpdate(request.accountId());

		validateOperationalAccount(account);
		validateAmount(request.amount());

		BigDecimal balanceBefore = account.getBalance();
		BigDecimal balanceAfter = balanceBefore.add(request.amount());

		account.setBalance(balanceAfter);
		accountRepository.save(account);

		Administrator administrator = administratorService.getDefaultAdministrator();

		BankTransaction transaction = BankTransaction
				.builder()
				.reference(generateReference(TransactionType.CREDIT))
				.transactionType(TransactionType.CREDIT)
				.amount(request.amount())
				.sourceAccount(null)
				.destinationAccount(account)
				.sourceBalanceBefore(null)
				.sourceBalanceAfter(null)
				.destinationBalanceBefore(balanceBefore)
				.destinationBalanceAfter(balanceAfter)
				.description(normalizeOptionalText(request.description()))
				.performedBy(administrator)
				.build();

		BankTransaction savedTransaction = transactionRepository.saveAndFlush(transaction);

		return mapToResponse(savedTransaction);
	}

	@Transactional
	public BankTransactionResponse debit(DebitRequest request) {
		Account account = findAccountForUpdate(request.accountId());

		validateOperationalAccount(account);
		validateAmount(request.amount());
		validateSufficientBalance(account, request.amount());

		BigDecimal balanceBefore = account.getBalance();
		BigDecimal balanceAfter = balanceBefore.subtract(request.amount());

		account.setBalance(balanceAfter);
		accountRepository.save(account);

		Administrator administrator = administratorService.getDefaultAdministrator();

		BankTransaction transaction = BankTransaction
				.builder()
				.reference(generateReference(TransactionType.DEBIT))
				.transactionType(TransactionType.DEBIT)
				.amount(request.amount())
				.sourceAccount(account)
				.destinationAccount(null)
				.sourceBalanceBefore(balanceBefore)
				.sourceBalanceAfter(balanceAfter)
				.destinationBalanceBefore(null)
				.destinationBalanceAfter(null)
				.description(normalizeOptionalText(request.description()))
				.performedBy(administrator)
				.build();

		BankTransaction savedTransaction =transactionRepository.saveAndFlush(transaction);

		return mapToResponse(savedTransaction);
	}

	@Transactional
	public BankTransactionResponse transfer(TransferRequest request) {
		validateAmount(request.amount());

		if(request.sourceAccountId().equals(request.destinationAccountId()))
			throw new BusinessException("La cuenta de origen y destino deben ser diferentes");

		Long firstAccountId = Math.min(request.sourceAccountId(), request.destinationAccountId());
		Long secondAccountId = Math.max(request.sourceAccountId(), request.destinationAccountId());

		Account firstAccount = findAccountForUpdate(firstAccountId);
		Account secondAccount = findAccountForUpdate(secondAccountId);

		Account sourceAccount = firstAccount.getId().equals(request.sourceAccountId()) ? firstAccount : secondAccount;
		Account destinationAccount = firstAccount.getId().equals(request.destinationAccountId()) ? firstAccount	: secondAccount;

		validateOperationalAccount(sourceAccount);
		validateOperationalAccount(destinationAccount);

		validateSufficientBalance(sourceAccount, request.amount());

		BigDecimal sourceBalanceBefore = sourceAccount.getBalance();
		BigDecimal destinationBalanceBefore = destinationAccount.getBalance();

		BigDecimal sourceBalanceAfter = sourceBalanceBefore.subtract(request.amount());
		BigDecimal destinationBalanceAfter = destinationBalanceBefore.add(request.amount());

		sourceAccount.setBalance(sourceBalanceAfter);
		destinationAccount.setBalance(destinationBalanceAfter);

		accountRepository.saveAll(List.of(sourceAccount, destinationAccount));

		Administrator administrator = administratorService.getDefaultAdministrator();

		BankTransaction transaction = BankTransaction
				.builder()
				.reference(generateReference(TransactionType.TRANSFER))
				.transactionType(TransactionType.TRANSFER)
				.amount(request.amount())
				.sourceAccount(sourceAccount)
				.destinationAccount(destinationAccount)
				.sourceBalanceBefore(sourceBalanceBefore)
				.sourceBalanceAfter(sourceBalanceAfter)
				.destinationBalanceBefore(destinationBalanceBefore)
				.destinationBalanceAfter(destinationBalanceAfter)
				.description(normalizeOptionalText(request.description()))
				.performedBy(administrator)
				.build();

		BankTransaction savedTransaction = transactionRepository.saveAndFlush(transaction);

		return mapToResponse(savedTransaction);
	}

	@Transactional(readOnly = true)
	public List<BankTransactionResponse> getTransactions() {
		return transactionRepository
				.findAllByOrderByCreatedAtDesc()
				.stream()
				.map(this::mapToResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public BankTransactionResponse getTransactionById(Long id) {
		BankTransaction transaction = transactionRepository
				.findByIdWithDetails(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Transaccion con ID: " + id + " no encontrada"
				));

		return mapToResponse(transaction);
	}

	@Transactional(readOnly = true)
	public List<BankTransactionResponse> getTransactionsByAccountId(Long accountId) {
		if(!accountRepository.existsById(accountId))
			throw new ResourceNotFoundException("Cuenta con ID: " + accountId + " no encontrada");

		return transactionRepository
				.findAllByAccountId(accountId)
				.stream()
				.map(this::mapToResponse)
				.toList();
	}

	private Account findAccountForUpdate(Long accountId) {
		return accountRepository
				.findByIdForUpdate(accountId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Cuenta con ID: " + accountId + " no encontrada"
				));
	}

	private void validateOperationalAccount(Account account) {
		if(!Boolean.TRUE.equals(account.getActive()))
			throw new BusinessException("La cuenta " + account.getAccountNumber() + " se encuentra inactiva");

		if(!Boolean.TRUE.equals(account.getCustomer().getActive()))
			throw new BusinessException("El cliente propietario de la cuenta " + account.getAccountNumber() + " se encuentra inactivo");
	}

	private void validateAmount(BigDecimal amount) {
		if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
			throw new BusinessException("El monto de la operacion debe ser mayor que cero");
	}

	private void validateSufficientBalance(Account account, BigDecimal amount) {
		if(account.getBalance().compareTo(amount) < 0)
			throw new BusinessException("Saldo insuficiente en la cuenta: "	+ account.getAccountNumber() + ". Saldo disponible: " + account.getBalance());
	}

	private String generateReference(TransactionType type) {
		String prefix = switch(type) {
			case CREDIT		-> "CRD";
			case DEBIT 		-> "DBT";
			case TRANSFER 	-> "TRF";
		};

		String reference;

		do {
			String uuid = UUID
					.randomUUID()
					.toString()
					.replace("-", "")
					.substring(0, 20)
					.toUpperCase(Locale.ROOT);

			reference = prefix + "-" + uuid;
		} 	while(transactionRepository.existsByReference(reference));

		return reference;
	}

	private BankTransactionResponse mapToResponse(BankTransaction transaction) {
		Account sourceAccount = transaction.getSourceAccount();
		Account destinationAccount = transaction.getDestinationAccount();

		return new BankTransactionResponse(
				transaction.getId(),
				transaction.getReference(),
				transaction.getTransactionType(),
				transaction.getAmount(),

				sourceAccount != null ? sourceAccount.getId() : null,
				sourceAccount != null ? sourceAccount.getAccountNumber() : null,

				transaction.getSourceBalanceBefore(),
				transaction.getSourceBalanceAfter(),

				destinationAccount != null ? destinationAccount.getId()	: null,
				destinationAccount != null ? destinationAccount.getAccountNumber() : null,

				transaction.getDestinationBalanceBefore(),
				transaction.getDestinationBalanceAfter(),

				transaction.getDescription(),

				transaction.getPerformedBy().getId(),
				transaction.getPerformedBy().getName(),

				transaction.getCreatedAt()
		);
	}

	private String normalizeOptionalText(String value) {
		if(value == null)
			return null;

		String normalizedValue = value.trim();

		return normalizedValue.isEmpty() ? null	: normalizedValue;
	}

}