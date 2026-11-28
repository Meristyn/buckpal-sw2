package io.reflectoring.buckpal.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de API contra una instancia ya en ejecución de BuckPal.
 * Valida códigos HTTP, tiempo máximo de respuesta y reglas/valores de negocio
 * sin asumir saldos fijos iniciales.
 */
class AccountApiTest {

	private static final long TRANSFER_THRESHOLD = 10_000L;

	private static String baseUrl;
	private static long maxResponseMs;
	private static HttpClient client;
	private static ObjectMapper objectMapper;

	@BeforeAll
	static void init() {
		String configuredUrl = System.getProperty("api.baseUrl",
				System.getenv().getOrDefault("API_BASE_URL", "http://localhost:8080"));
		baseUrl = configuredUrl.endsWith("/") ? configuredUrl.substring(0, configuredUrl.length() - 1) : configuredUrl;
		maxResponseMs = Long.parseLong(System.getProperty("api.maxResponseMs",
				System.getenv().getOrDefault("API_MAX_RESPONSE_MS", "2000")));
		client = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.build();
		objectMapper = new ObjectMapper();
	}

	@Test
	@DisplayName("API01: GET /accounts/1/balance responde 200 con saldo válido dentro del umbral de tiempo")
	void debeConsultarSaldoYResponderDentroDelUmbral() throws Exception {
		TimedResponse response = get("/accounts/1/balance");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);

		JsonNode json = objectMapper.readTree(response.body());
		assertThat(json.get("accountId").asLong()).isEqualTo(1L);
		assertThat(json.get("balance").bigIntegerValue()).isNotNull();
	}

	@Test
	@DisplayName("API02: GET /accounts/{id}/balance responde 404 para una cuenta inexistente")
	void debeDevolver404ParaCuentaInexistente() throws Exception {
		TimedResponse response = get("/accounts/999999/balance");

		assertThat(response.statusCode()).isEqualTo(404);
		assertThat(response.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);
	}

	@Test
	@DisplayName("API03: POST /accounts/send transfiere correctamente y actualiza saldos origen/destino")
	void debeTransferirDineroYActualizarSaldos() throws Exception {
		long transferAmount = 10L;
		long sourceId = 1L;
		long targetId = 2L;
		BigInteger beforeSource = fetchBalance(sourceId);
		if (beforeSource.compareTo(BigInteger.valueOf(transferAmount)) < 0) {
			sourceId = 3L;
			targetId = 1L;
			beforeSource = fetchBalance(sourceId);
		}
		BigInteger beforeTarget = fetchBalance(targetId);

		String body = """
				{
				  "sourceAccountId": %d,
				  "targetAccountId": %d,
				  "amount": %d
				}
				""".formatted(sourceId, targetId, transferAmount);

		TimedResponse response = postJson("/accounts/send", body);

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);
		assertThat(response.body().trim()).isEqualTo("true");

		BigInteger afterSource = fetchBalance(sourceId);
		BigInteger afterTarget = fetchBalance(targetId);

		assertThat(afterSource).isEqualTo(beforeSource.subtract(BigInteger.valueOf(transferAmount)));
		assertThat(afterTarget).isEqualTo(beforeTarget.add(BigInteger.valueOf(transferAmount)));
	}

	@Test
	@DisplayName("API04: POST /accounts/send responde 400 cuando el monto no es positivo o faltan campos")
	void debeRechazarSolicitudInvalidaCon400() throws Exception {
		TimedResponse zeroAmount = postJson("/accounts/send", """
				{
				  "sourceAccountId": 1,
				  "targetAccountId": 2,
				  "amount": 0
				}
				""");
		assertThat(zeroAmount.statusCode()).isEqualTo(400);
		assertThat(zeroAmount.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);

		TimedResponse missingSource = postJson("/accounts/send", """
				{
				  "targetAccountId": 2,
				  "amount": 50
				}
				""");
		assertThat(missingSource.statusCode()).isEqualTo(400);
		assertThat(missingSource.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);
	}

	@Test
	@DisplayName("API05: POST /accounts/send responde 422 ante saldo insuficiente sin alterar saldos")
	void debeRechazarTransferenciaConSaldoInsuficiente() throws Exception {
		// Seleccionamos la cuenta con menor saldo disponible (< umbral) para garantizar que falle por saldo insuficiente
		long sourceId = 2L;
		long targetId = 1L;
		BigInteger beforeSource = fetchBalance(sourceId);
		BigInteger beforeTarget = fetchBalance(targetId);

		if (beforeSource.compareTo(BigInteger.valueOf(TRANSFER_THRESHOLD)) >= 0
				&& beforeTarget.compareTo(BigInteger.valueOf(TRANSFER_THRESHOLD)) < 0) {
			sourceId = 1L;
			targetId = 2L;
			BigInteger tmp = beforeSource;
			beforeSource = beforeTarget;
			beforeTarget = tmp;
		}

		BigInteger excessiveForBalance = beforeSource.add(BigInteger.ONE);
		String body = """
				{
				  "sourceAccountId": %d,
				  "targetAccountId": %d,
				  "amount": %s
				}
				""".formatted(sourceId, targetId, excessiveForBalance.toString());

		TimedResponse response = postJson("/accounts/send", body);

		assertThat(response.statusCode()).isEqualTo(422);
		assertThat(response.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);
		if (excessiveForBalance.compareTo(BigInteger.valueOf(TRANSFER_THRESHOLD)) <= 0) {
			assertThat(response.body().trim()).isEqualTo("false");
		}

		assertThat(fetchBalance(sourceId)).isEqualTo(beforeSource);
		assertThat(fetchBalance(targetId)).isEqualTo(beforeTarget);
	}

	@Test
	@DisplayName("API06: POST /accounts/send responde 422 cuando el monto supera el límite por transferencia")
	void debeRechazarTransferenciaQueExcedeElLimite() throws Exception {
		BigInteger beforeSource = fetchBalance(3L);
		BigInteger beforeTarget = fetchBalance(1L);
		long overThresholdAmount = TRANSFER_THRESHOLD + 1L;

		String body = """
				{
				  "sourceAccountId": 3,
				  "targetAccountId": 1,
				  "amount": %d
				}
				""".formatted(overThresholdAmount);

		TimedResponse response = postJson("/accounts/send", body);

		assertThat(response.statusCode()).isEqualTo(422);
		assertThat(response.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);

		assertThat(fetchBalance(3L)).isEqualTo(beforeSource);
		assertThat(fetchBalance(1L)).isEqualTo(beforeTarget);
	}

	@Test
	@DisplayName("API07: POST /accounts/2/deposit responde 200 con monto positivo y 400 con monto inválido")
	void debeValidarContratoDeDeposito() throws Exception {
		TimedResponse okResponse = postJson("/accounts/2/deposit", """
				{
				  "amount": 25
				}
				""");

		assertThat(okResponse.statusCode()).isEqualTo(200);
		assertThat(okResponse.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);
		assertThat(okResponse.body().trim()).isEqualTo("true");

		TimedResponse badResponse = postJson("/accounts/2/deposit", """
				{
				  "amount": 0
				}
				""");
		assertThat(badResponse.statusCode()).isEqualTo(400);
		assertThat(badResponse.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);
	}

	@Test
	@DisplayName("API08: GET /v3/api-docs expone el contrato OpenAPI con los endpoints REST")
	void debeExponerEspecificacionOpenApi() throws Exception {
		TimedResponse response = get("/v3/api-docs");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.elapsedMs()).isLessThanOrEqualTo(maxResponseMs);

		JsonNode spec = objectMapper.readTree(response.body());
		assertThat(spec.path("paths").has("/accounts/send")).isTrue();
		assertThat(spec.path("paths").has("/accounts/{id}/balance")).isTrue();
		assertThat(spec.path("paths").has("/accounts/{id}/deposit")).isTrue();
		assertThat(spec.path("paths").has("/transfer")).isFalse();
		assertThat(spec.path("paths").has("/balance")).isFalse();
	}

	private BigInteger fetchBalance(long accountId) throws Exception {
		TimedResponse response = get("/accounts/" + accountId + "/balance");
		assertThat(response.statusCode()).isEqualTo(200);
		JsonNode json = objectMapper.readTree(response.body());
		return json.get("balance").bigIntegerValue();
	}

	private TimedResponse get(String path) throws Exception {
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(baseUrl + path))
				.timeout(Duration.ofSeconds(10))
				.GET()
				.build();
		return sendTimed(request);
	}

	private TimedResponse postJson(String path, String jsonBody) throws Exception {
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(baseUrl + path))
				.timeout(Duration.ofSeconds(10))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(jsonBody))
				.build();
		return sendTimed(request);
	}

	private TimedResponse sendTimed(HttpRequest request) throws Exception {
		long startNanos = System.nanoTime();
		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
		return new TimedResponse(response.statusCode(), response.body(), elapsedMs);
	}

	private record TimedResponse(int statusCode, String body, long elapsedMs) {
	}

}
