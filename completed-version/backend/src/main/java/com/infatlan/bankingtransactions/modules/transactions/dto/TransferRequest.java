package com.infatlan.bankingtransactions.modules.transactions.dto;


import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TransferRequest(
		
		@NotNull(message = "La cuenta de origen es obligatoria")
		@Positive(message = "El ID de la cuenta de origen debe ser positivo")
		Long sourceAccountId,

		@NotNull(message = "La cuenta de destino es obligatoria")
		@Positive(message = "El ID de la cuenta de destino debe ser positivo")
		Long destinationAccountId,

		@NotNull(message = "El monto es obligatorio")
		@DecimalMin(value = "0.01",	message = "El monto debe ser mayor o igual a 0.01")
		@Digits(integer = 17, fraction = 2, message = "El monto debe contener como maximo 17 enteros y 2 decimales")
		BigDecimal amount,

		@Size(max = 500, message = "La descripcion no puede superar los 500 caracteres")
		String description
		
) { }