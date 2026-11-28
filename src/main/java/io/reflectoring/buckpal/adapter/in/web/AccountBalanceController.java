package io.reflectoring.buckpal.adapter.in.web;

import io.reflectoring.buckpal.application.domain.model.Account.AccountId;
import io.reflectoring.buckpal.application.domain.model.Money;
import io.reflectoring.buckpal.application.port.in.GetAccountBalanceUseCase;
import io.reflectoring.buckpal.application.port.in.GetAccountBalanceUseCase.GetAccountBalanceQuery;
import io.reflectoring.buckpal.common.WebAdapter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigInteger;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@WebAdapter
@RestController
@RequiredArgsConstructor
@Tag(name = "Cuentas y Transferencias", description = "Operaciones REST de consulta de saldo, depósitos y transferencias entre cuentas.")
class AccountBalanceController {

	private final GetAccountBalanceUseCase getAccountBalanceUseCase;

	@Operation(
			summary = "Consultar saldo de una cuenta",
			description = "Calcula y devuelve el saldo actual de la cuenta indicada sumando el saldo base y la ventana de actividades.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Saldo obtenido correctamente",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountBalanceResponse.class))),
			@ApiResponse(responseCode = "400", description = "ID de cuenta con formato inválido",
					content = @Content),
			@ApiResponse(responseCode = "404", description = "La cuenta solicitada no existe",
					content = @Content),
			@ApiResponse(responseCode = "500", description = "Error interno inesperado del servidor",
					content = @Content)
	})
	@GetMapping(path = "/accounts/{id}/balance")
	ResponseEntity<AccountBalanceResponse> getAccountBalance(
			@Parameter(description = "ID numérico de la cuenta", example = "1", required = true)
			@PathVariable("id") Long id) {
		Money balance = getAccountBalanceUseCase.getAccountBalance(
				new GetAccountBalanceQuery(new AccountId(id)));
		return ResponseEntity.ok(new AccountBalanceResponse(id, balance.getAmount()));
	}

	@Schema(name = "AccountBalanceResponse", description = "Saldo actual de una cuenta")
	record AccountBalanceResponse(
			@Schema(description = "ID de la cuenta consultada", example = "1")
			Long accountId,
			@Schema(description = "Saldo disponible en la cuenta", example = "5000")
			BigInteger balance) {
	}

}
