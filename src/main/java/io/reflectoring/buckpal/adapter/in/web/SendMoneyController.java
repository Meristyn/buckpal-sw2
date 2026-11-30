package io.reflectoring.buckpal.adapter.in.web;

import io.reflectoring.buckpal.application.domain.model.Account.AccountId;
import io.reflectoring.buckpal.application.domain.model.Money;
import io.reflectoring.buckpal.application.port.in.SendMoneyCommand;
import io.reflectoring.buckpal.application.port.in.SendMoneyUseCase;
import io.reflectoring.buckpal.common.WebAdapter;
<<<<<<< HEAD
=======
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
>>>>>>> 577ca93435459c4a448e7de62543ed54242e5950
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@WebAdapter
@RestController
@RequiredArgsConstructor
@Tag(name = "Cuentas y Transferencias", description = "Operaciones REST de consulta de saldo, depósitos y transferencias entre cuentas.")
class SendMoneyController {

	private final SendMoneyUseCase sendMoneyUseCase;

<<<<<<< HEAD
=======
	@Operation(
			summary = "Transferir dinero entre cuentas",
			description = "Transfiere un monto positivo desde una cuenta de origen hacia una cuenta de destino respetando el saldo disponible y el límite máximo por transferencia.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Transferencia ejecutada correctamente",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class))),
			@ApiResponse(responseCode = "400", description = "Solicitud inválida (campos nulos, monto no positivo o JSON mal formado)",
					content = @Content),
			@ApiResponse(responseCode = "404", description = "Alguna de las cuentas no existe",
					content = @Content),
			@ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (saldo insuficiente o monto por encima del límite permitido)",
					content = @Content),
			@ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor",
					content = @Content)
	})
>>>>>>> 577ca93435459c4a448e7de62543ed54242e5950
	@PostMapping(path = "/accounts/send")
	ResponseEntity<Boolean> sendMoney(@Valid @RequestBody SendMoneyRequest request) {
		SendMoneyCommand command = new SendMoneyCommand(
				new AccountId(request.sourceAccountId()),
				new AccountId(request.targetAccountId()),
				Money.of(request.amount()));

		boolean executed = sendMoneyUseCase.sendMoney(command);
		if (executed) {
			return ResponseEntity.ok(true);
		}
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(false);
	}

<<<<<<< HEAD
	record SendMoneyRequest(
			@NotNull Long sourceAccountId,
			@NotNull Long targetAccountId,
=======
	@Schema(name = "SendMoneyRequest", description = "Datos requeridos para transferir dinero entre dos cuentas")
	record SendMoneyRequest(
			@Schema(description = "ID de la cuenta de origen", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
			@NotNull Long sourceAccountId,
			@Schema(description = "ID de la cuenta de destino", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
			@NotNull Long targetAccountId,
			@Schema(description = "Monto entero positivo a transferir", example = "500", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
>>>>>>> 577ca93435459c4a448e7de62543ed54242e5950
			@NotNull @Positive Long amount) {
	}

}