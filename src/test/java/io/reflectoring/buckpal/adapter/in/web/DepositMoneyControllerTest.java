package io.reflectoring.buckpal.adapter.in.web;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.reflectoring.buckpal.application.domain.model.Account.AccountId;
import io.reflectoring.buckpal.application.domain.model.Money;
import io.reflectoring.buckpal.application.port.in.DepositMoneyCommand;
import io.reflectoring.buckpal.application.port.in.DepositMoneyUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DepositMoneyController.class)
@Import(RestApiExceptionHandler.class)
class DepositMoneyControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private DepositMoneyUseCase depositMoneyUseCase;

	@Test
	void depositaDineroEInvocaElCasoDeUso() throws Exception {
		DepositMoneyCommand expected = new DepositMoneyCommand(new AccountId(1L), Money.of(250L));
		when(depositMoneyUseCase.depositMoney(eq(expected))).thenReturn(true);

		mockMvc.perform(post("/accounts/1/deposit")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "amount": 250
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(content().string("true"));

		then(depositMoneyUseCase).should().depositMoney(expected);
	}

	@Test
	void devuelve400CuandoElMontoNoEsPositivo() throws Exception {
		mockMvc.perform(post("/accounts/1/deposit")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "amount": 0
								}
								"""))
				.andExpect(status().isBadRequest());
	}

}
