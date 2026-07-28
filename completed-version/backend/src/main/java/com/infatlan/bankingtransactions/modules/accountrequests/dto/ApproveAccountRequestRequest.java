package com.infatlan.bankingtransactions.modules.accountrequests.dto;

import jakarta.validation.constraints.Size;

public record ApproveAccountRequestRequest(
		
		@Size(min = 10, max = 500, message = "El motivo de aprobacion de la solicitud no puede tener menos de 10 caracteres ni mas de 500 caracteres")
		String approvalReason
		
) {}