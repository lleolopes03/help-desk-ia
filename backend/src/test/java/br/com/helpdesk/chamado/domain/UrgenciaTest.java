package br.com.helpdesk.chamado.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UrgenciaTest {

	private static final Instant CRIADO_EM = Instant.parse("2026-01-10T09:00:00Z");

	@ParameterizedTest
	@CsvSource({ "CRITICA,4", "ALTA,8", "MEDIA,24", "BAIXA,72" })
	void devePossuirPrazoEmHorasConformeAUrgencia(Urgencia urgencia, long horas) {
		assertThat(urgencia.prazo()).isEqualTo(Duration.ofHours(horas));
	}

	@ParameterizedTest
	@CsvSource({
			"CRITICA,2026-01-10T13:00:00Z",
			"ALTA,2026-01-10T17:00:00Z",
			"MEDIA,2026-01-11T09:00:00Z",
			"BAIXA,2026-01-13T09:00:00Z" })
	void deveCalcularPrazoAPartirDaCriacao(Urgencia urgencia, Instant esperado) {
		assertThat(urgencia.calcularPrazoAtendimento(CRIADO_EM)).isEqualTo(esperado);
	}
}
