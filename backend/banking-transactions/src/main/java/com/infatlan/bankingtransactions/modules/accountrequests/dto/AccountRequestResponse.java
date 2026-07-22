package com.infatlan.bankingtransactions.modules.accountrequests.dto;

import java.time.LocalDateTime;

import com.infatlan.bankingtransactions.modules.accountrequests.enums.AccountStatus;

public record AccountRequestResponse(
		Long id,
		String code,
		LocalDateTime requestDate,
		AccountStatus status,
		String observations,
		LocalDateTime updatedAt,

		Long registeredById,
		String registeredByName,
				
		Long customerId,
		String customerCode,
		String customerFullName,		
		String customerIdentityNumber,
		
		Long accountId,
		String accountCode,
		String accountName
) {}