package com.infatlan.bankingtransactions.shared.exception;


import java.time.LocalDateTime;
import java.util.Map;

public record ApiErrorResponse(
		
		LocalDateTime timestamp,
		Integer status,
		String error,
		String message,
		String path,
		Map<String, String> validationErrors
		
) { }