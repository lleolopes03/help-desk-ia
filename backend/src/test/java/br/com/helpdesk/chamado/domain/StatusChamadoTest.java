package br.com.helpdesk.chamado.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class StatusChamadoTest {

	private static final Map<StatusChamado, Set<StatusChamado>> PERMITIDAS = Map.of(
			StatusChamado.ABERTO, Set.of(StatusChamado.EM_ATENDIMENTO),
			StatusChamado.EM_ATENDIMENTO, Set.of(StatusChamado.RESOLVIDO),
			StatusChamado.RESOLVIDO, Set.of(StatusChamado.FECHADO, StatusChamado.EM_ATENDIMENTO),
			StatusChamado.FECHADO, Set.of());

	@ParameterizedTest
	@EnumSource(StatusChamado.class)
	void deveAceitarApenasOsDestinosPrevistos(StatusChamado origem) {
		for (StatusChamado destino : StatusChamado.values()) {
			assertThat(origem.podeIrPara(destino))
					.as("%s -> %s", origem, destino)
					.isEqualTo(PERMITIDAS.get(origem).contains(destino));
		}
	}

	@Test
	void fechadoDeveSerTerminal() {
		for (StatusChamado destino : StatusChamado.values()) {
			assertThat(StatusChamado.FECHADO.podeIrPara(destino)).isFalse();
		}
	}
}
