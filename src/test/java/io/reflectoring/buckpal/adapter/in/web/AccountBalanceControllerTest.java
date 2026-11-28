package io.reflectoring.buckpal.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.reflectoring.buckpal.application.domain.model.Account.AccountId;
import io.reflectoring.buckpal.application.domain.model.Money;
import io.reflectoring.buckpal.application.port.in.GetAccountBalanceUseCase;
import io.reflectoring.buckpal.application.port.in.GetAccountBalanceUseCase.GetAccountBalanceQuery;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccountBalanceController.class)
@Import(RestApiExceptionHandler.class)
class AccountBalanceControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private GetAccountBalanceUseCase getAccountBalanceUseCase;

	@Test
	void devuelveSaldoEnJsonCuandoLaCuentaExiste() throws Exception {
		when(getAccountBalanceUseCase.getAccountBalance(new GetAccountBalanceQuery(new AccountId(1L))))
				.thenReturn(Money.of(5000L));

		mockMvc.perform(get("/accounts/1/balance"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accountId").value(1))
				.andExpect(jsonPath("$.balance").value(5000));
	}

	@Test
	void devuelve404CuandoLaCuentaNoExiste() throws Exception {
		when(getAccountBalanceUseCase.getAccountBalance(new GetAccountBalanceQuery(new AccountId(999L))))
				.thenThrow(new EntityNotFoundException("Account 999 not found"));

		mockMvc.perform(get("/accounts/999/balance"))
				.andExpect(status().isNotFound());
	}

	@Test
	void devuelve400CuandoElIdNoEsNumerico() throws Exception {
		mockMvc.perform(get("/accounts/abc/balance"))
				.andExpect(status().isBadRequest());
	}

}
