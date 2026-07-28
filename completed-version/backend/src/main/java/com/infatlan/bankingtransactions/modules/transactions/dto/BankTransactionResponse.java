package com.infatlan.bankingtransactions.modules.transactions.dto;


import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.infatlan.bankingtransactions.modules.transactions.enums.TransactionType;

public record BankTransactionResponse(
		
		Long id,
		String reference,
		TransactionType transactionType,
		BigDecimal amount,

		Long sourceAccountId,
		String sourceAccountNumber,
		BigDecimal sourceBalanceBefore,
		BigDecimal sourceBalanceAfter,

		Long destinationAccountId,
		String destinationAccountNumber,
		BigDecimal destinationBalanceBefore,
		BigDecimal destinationBalanceAfter,

		String description,

		Long performedById,
		String performedByName,

		LocalDateTime createdAt
		
) {}
