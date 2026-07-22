package com.infatlan.bankingtransactions.modules.accountrequests.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAccountRequestRequest(
		
		@NotBlank(message = "El codigo de la transaccion no puede estar vacio")
		@Pattern(regexp = "^[A-Z]{3}-\\d{4}$", message = "El codigo de la transaccion debe tener el formato ABC-0123")
		String code,
		
		@NotNull(message = "El ID del cliente no puede estar vacio")		
		Long customerID,
		
		@NotNull(message = "El ID de la cuenta no puede estar vacio")
		Long accountID,
		
		@Size(min = 10, max = 500, message = "Las observaciones de la solicitud no pueden tener menos de 10 caracteres ni mas de 500 caracteres")
		String observations
				
) {}