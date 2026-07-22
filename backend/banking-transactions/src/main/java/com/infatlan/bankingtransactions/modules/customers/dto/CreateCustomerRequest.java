package com.infatlan.bankingtransactions.modules.customers.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
		
		@NotBlank(message = "El codigo del cliente no puede estar vacio")
		@Pattern(regexp = "^[A-Z]{3}-\\d{4}$", message = "El codigo del cliente debe tener el formato AAA-1234")
		String code,
		
		@NotBlank(message = "El numero de identificacion del cliente no puede estar vacio")
		@Pattern(regexp = "[0-9]{4}-[0-9]{4}-[0-9]{5}", message = "El numero de identificacion del cliente debe tener el formato 1234-5678-90123")
		@Size(min = 15, max = 15, message = "El numero de identificacion del cliente debe tener exactamente 15 caracteres")
		String identityNumber,
		
		@NotBlank(message = "El nombre completo del cliente no puede estar vacio")
		@Size(min = 10, max = 150, message = "El nombre completo del cliente debe tener entre 10 y 150 caracteres")
		String fullName,
		
		@Size(max = 15, message = "El numero de telefono del cliente no puede tener mas de 15 caracteres")
		String phoneNumber,
		
		@Size(max = 100, message = "El correo electronico del cliente no puede tener mas de 100 caracteres")
		String email,
		
		@Size(max = 250, message = "La direccion del cliente no puede tener mas de 250 caracteres")
		String address
		
) {}