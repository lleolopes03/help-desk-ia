package br.com.helpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

// Sobe a aplicação inteira contra um PostgreSQL real (Testcontainers), com o Flyway rodando.
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HealthEndpointTests {

	@LocalServerPort
	private int porta;

	@Test
	void healthDeveResponderUp() throws Exception {
		HttpRequest requisicao = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + "/actuator/health")).build();

		HttpResponse<String> resposta = HttpClient.newHttpClient().send(requisicao, HttpResponse.BodyHandlers.ofString());

		assertThat(resposta.statusCode()).isEqualTo(200);
		assertThat(resposta.body()).contains("\"status\":\"UP\"");
	}
}
