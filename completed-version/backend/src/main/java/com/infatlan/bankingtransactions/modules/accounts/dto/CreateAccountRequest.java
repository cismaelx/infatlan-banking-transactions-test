package com.infatlan.bankingtransactions.modules.accounts.dto;


import com.infatlan.bankingtransactions.modules.accounts.enums.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
		
		@NotBlank(message = "El numero de cuenta es obligatorio")
		@Pattern(regexp = "^[0-9]{10,20}$", message = "El numero de cuenta debe tener entre 10 y 20 digitos")
		String accountNumber,
		
		@NotNull(message = "El cliente es obligatorio")
		Long customerId,
		
		@NotNull(message = "El tipo de cuenta es obligatorio")
		AccountType accountType,
		
		@Size(max = 250, message = "La descripcion no puede superar los 250 caracteres")
		String description
		
) { }
