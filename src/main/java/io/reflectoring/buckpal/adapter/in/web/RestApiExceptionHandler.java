package io.reflectoring.buckpal.adapter.in.web;

import io.reflectoring.buckpal.application.domain.service.ThresholdExceededException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = {
		SendMoneyController.class,
		AccountBalanceController.class,
		DepositMoneyController.class
})
class RestApiExceptionHandler {

	private static final String ERROR = "error";

	@ExceptionHandler(ThresholdExceededException.class)
	ResponseEntity<Map<String, String>> handleThresholdExceeded(ThresholdExceededException ex) {
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
				.body(Map.of(ERROR, ex.getMessage()));
	}

	@ExceptionHandler(EntityNotFoundException.class)
	ResponseEntity<Map<String, String>> handleEntityNotFound(EntityNotFoundException ex) {
		String message = ex.getMessage() != null ? ex.getMessage() : "Account not found";
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(Map.of(ERROR, message));
	}

	@ExceptionHandler({
			MethodArgumentNotValidException.class,
			ConstraintViolationException.class,
			MethodArgumentTypeMismatchException.class,
			HttpMessageNotReadableException.class,
			IllegalArgumentException.class
	})
	ResponseEntity<Map<String, String>> handleBadRequest(Exception ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(Map.of(ERROR, "Invalid request parameters"));
	}

}
