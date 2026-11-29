package io.reflectoring.buckpal.adapter.in.web;

import io.reflectoring.buckpal.application.domain.model.Account.AccountId;
import io.reflectoring.buckpal.application.domain.model.Money;
import io.reflectoring.buckpal.application.port.in.DepositMoneyCommand;
import io.reflectoring.buckpal.application.port.in.DepositMoneyUseCase;
import io.reflectoring.buckpal.common.WebAdapter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@WebAdapter
@RestController
@RequiredArgsConstructor
@Tag(name = "Cuentas y Transferencias", description = "Operaciones REST de consulta de saldo, depósitos y transferencias entre cuentas.")
class DepositMoneyController {

	private final DepositMoneyUseCase depositMoneyUseCase;

	@Operation(
			summary = "Depositar dinero en una cuenta",
			description = "Registra un depósito de un monto entero positivo en la cuenta destino indicada.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Depósito ejecutado correctamente",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class))),
			@ApiResponse(responseCode = "400", description = "Solicitud inválida (ID no numérico o monto nulo/no positivo)",
					content = @Content),
			@ApiResponse(responseCode = "404", description = "La cuenta destino no existe",
					content = @Content),
			@ApiResponse(responseCode = "422", description = "El depósito no pudo ser procesado por regla de negocio",
					content = @Content),
			@ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor",
					content = @Content)
	})
	@PostMapping(path = "/accounts/{id}/deposit")
	ResponseEntity<Boolean> depositMoney(
			@Parameter(description = "ID numérico de la cuenta destino", example = "1", required = true)
			@PathVariable("id") Long id,
			@Valid @RequestBody DepositMoneyRequest request) {
		DepositMoneyCommand command = new DepositMoneyCommand(
				new AccountId(id),
				Money.of(request.amount()));

		boolean executed = depositMoneyUseCase.depositMoney(command);
		if (executed) {
			return ResponseEntity.ok(true);
		}
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(false);
	}

	@Schema(name = "DepositMoneyRequest", description = "Datos requeridos para depositar dinero en una cuenta")
	record DepositMoneyRequest(
			@Schema(description = "Monto entero positivo a depositar", example = "250", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
			@NotNull @Positive Long amount) {
	}

}
