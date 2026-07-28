package com.infatlan.bankingtransactions.modules.accounts.dto;


import com.infatlan.bankingtransactions.modules.accounts.enums.AccountType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateAccountRequest(
		
		@NotNull(message = "El tipo de cuenta es obligatorio")
		AccountType accountType,
		
		@Size(max = 250, message = "La descripcion no puede exceder los 250 caracteres")
		String description
		
) { }