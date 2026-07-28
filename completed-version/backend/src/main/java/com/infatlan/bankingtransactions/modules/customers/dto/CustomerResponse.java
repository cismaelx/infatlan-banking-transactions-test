package com.infatlan.bankingtransactions.modules.customers.dto;


import java.time.LocalDateTime;

public record CustomerResponse(
		
		Long id,
		
		String code,
		String identityNumber,
		String fullName,
		String phoneNumber,
		String email,
		String address,
		Boolean active,
		
		LocalDateTime createdAt,
		LocalDateTime updatedAt
		
) { }