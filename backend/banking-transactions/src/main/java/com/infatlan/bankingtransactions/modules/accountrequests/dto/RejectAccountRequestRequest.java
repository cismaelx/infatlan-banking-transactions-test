package com.infatlan.bankingtransactions.modules.accountrequests.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectAccountRequestRequest(
		
		@NotBlank(message = "El motivo de rechazo de la solicitud no puede estar vacio")
		@Size(min = 10, max = 500, message = "El motivo de rechazo de la solicitud no puede tener menos de 10 caracteres ni mas de 500 caracteres")
		String rejectionReason
		
) {}