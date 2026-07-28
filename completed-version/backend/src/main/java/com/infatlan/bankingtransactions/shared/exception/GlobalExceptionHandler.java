package com.infatlan.bankingtransactions.shared.exception;


import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleResourceNotFound(ResourceNotFoundException exception, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.NOT_FOUND,
				exception.getMessage(),
				request,
				Map.of()
		);
	}

	@ExceptionHandler({
			BusinessException.class,
			DuplicateResourceException.class
	})
	public ResponseEntity<ApiErrorResponse> handleBusinessConflict(	RuntimeException exception, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.CONFLICT,
				exception.getMessage(),
				request,
				Map.of()
		);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException exception, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				exception.getMessage(),
				request,
				Map.of()
		);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException exception, HttpServletRequest request) {
		Map<String, String> validationErrors = new LinkedHashMap<>();

		exception
			.getBindingResult()
			.getFieldErrors()
			.forEach(fieldError -> validationErrors.putIfAbsent(
					fieldError.getField(),
					Objects.requireNonNullElse(
							fieldError.getDefaultMessage(),
							"El valor proporcionado no es valido."
					)
			));
		
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				"Existen campos invalidos en la solicitud",
				request,
				validationErrors
		);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleUnreadableMessage(HttpMessageNotReadableException exception, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				"El cuerpo de la solicitud contiene datos invalidos o tiene un formato incorrecto.",
				request,
				Map.of()
		);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException exception,	HttpServletRequest request) {
		return buildResponse(
				HttpStatus.CONFLICT,
				"No se pudo completar la operacion porque los datos entran en conflicto con un registro existente.",
				request,
				Map.of()
		);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnexpectedException(Exception exception, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"Ocurrio un error interno inesperado.",
				request,
				Map.of()
		);
	}

	private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String message, HttpServletRequest request, Map<String, String> validationErrors) {
		ApiErrorResponse response = new ApiErrorResponse(
				LocalDateTime.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getRequestURI(),
				validationErrors
		);

		return ResponseEntity				
				.status(status)
				.body(response);
	}

}