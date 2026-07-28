package com.infatlan.bankingtransactions.modules.accounts.dto;

import java.time.LocalDateTime;

public record AccountResponse(
		
		Long id,
		String code,
		Double ammount,
		LocalDateTime registrationDate,
		String name,
		String description,
		Boolean active
		
) {}