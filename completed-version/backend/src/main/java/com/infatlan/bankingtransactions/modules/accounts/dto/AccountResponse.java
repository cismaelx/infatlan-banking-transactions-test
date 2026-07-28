package com.infatlan.bankingtransactions.modules.accounts.dto;


import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.infatlan.bankingtransactions.modules.accounts.enums.AccountCurrency;
import com.infatlan.bankingtransactions.modules.accounts.enums.AccountType;

public record AccountResponse(
		
		Long id,
		String accountNumber,
		
		Long cutomerId,
		String customerCode,
		String customerFullName,
		
		AccountType accountType,
		BigDecimal balance,
		AccountCurrency accountCurrency,
		String description,
		Boolean active,
		
		LocalDateTime createdAt,
		LocalDateTime updatedAt
		
) { }