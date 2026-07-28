package com.infatlan.bankingtransactions.modules.customers.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
		
		@NotBlank(message = "El codigo del cliente es obligatorio")
		@Pattern(regexp = "^[A-Za-z]{3}-[0-9]{4}$", message = "El codigo debe tener el formato AAA-0000")
		String code,

		@NotBlank(message = "El numero de identidad es obligatorio")
		@Pattern(regexp = "^[0-9]{4}-[0-9]{4}-[0-9]{5}$", message = "La identidad debe tener el formato 0000-0000-00000")
		String identityNumber,

		@NotBlank(message = "El nombre completo es obligatorio")
		@Size(min = 10, max = 150, message = "El nombre completo debe tener entre 10 y 150 caracteres")
		String fullName,

		@Size(max = 15, message = "El telefono no puede superar los 15 caracteres")
		String phoneNumber,

		@Email(message = "El correo electrónico no tiene un formato valido")
		@Size(max = 150, message = "El correo electronico no puede superar los 150 caracteres.")
		String email,

		@Size(max = 250, message = "La direccin no puede superar los 250 caracteres")
		String address
		
) { }