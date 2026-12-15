package br.com.helpdesk.chamado.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import br.com.helpdesk.chamado.domain.TransicaoInvalidaException;
import br.com.helpdesk.chamado.domain.Urgencia;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MudarStatusChamadoTest {

	private static final Instant ABERTURA = Instant.parse("2026-02-01T10:00:00Z");
	private static final Instant AGORA = ABERTURA.plusSeconds(600);
	private static final Long ID = 7L;

	@Mock
	private ChamadoRepository repositorio;

	private MudarStatusChamado mudarStatus;

	@BeforeEach
	void montar() {
		mudarStatus = new MudarStatusChamado(repositorio, Clock.fixed(AGORA, ZoneOffset.UTC));
	}

	private Chamado chamadoAberto() {
		return Chamado.abrir("Sem rede", "Sala 3", CategoriaChamado.INCIDENTE, Urgencia.MEDIA, 1L, ABERTURA);
	}

	@Test
	void deveColocarChamadoAbertoEmAtendimentoESalvar() {
		Chamado chamado = chamadoAberto();
		when(repositorio.buscarPorId(ID)).thenReturn(Optional.of(chamado));
		when(repositorio.salvar(chamado)).thenReturn(chamado);

		Chamado resultado = mudarStatus.executar(ID, StatusChamado.EM_ATENDIMENTO);

		assertThat(resultado.getStatus()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
		assertThat(resultado.getAtualizadoEm()).isEqualTo(AGORA);
		verify(repositorio).salvar(chamado);
	}

	@Test
	void deveResolverEFecharPassandoPeloMapaDeAcoes() {
		Chamado chamado = chamadoAberto();
		chamado.atender(ABERTURA);
		when(repositorio.buscarPorId(ID)).thenReturn(Optional.of(chamado));
		when(repositorio.salvar(chamado)).thenReturn(chamado);

		mudarStatus.executar(ID, StatusChamado.RESOLVIDO);
		Chamado fechado = mudarStatus.executar(ID, StatusChamado.FECHADO);

		assertThat(fechado.getStatus()).isEqualTo(StatusChamado.FECHADO);
	}

	@Test
	void deveRecusarPedidoParaVoltarAoStatusAberto() {
		Chamado chamado = chamadoAberto();
		when(repositorio.buscarPorId(ID)).thenReturn(Optional.of(chamado));

		assertThatThrownBy(() -> mudarStatus.executar(ID, StatusChamado.ABERTO))
				.isInstanceOf(TransicaoInvalidaException.class);

		verify(repositorio, never()).salvar(any());
	}

	@ParameterizedTest
	@EnumSource(value = StatusChamado.class, names = { "RESOLVIDO", "FECHADO" })
	void devePropagarTransicaoInvalidaDoDominioSemSalvar(StatusChamado destino) {
		Chamado chamado = chamadoAberto();
		when(repositorio.buscarPorId(ID)).thenReturn(Optional.of(chamado));

		assertThatThrownBy(() -> mudarStatus.executar(ID, destino)).isInstanceOf(TransicaoInvalidaException.class);

		assertThat(chamado.getStatus()).isEqualTo(StatusChamado.ABERTO);
		verify(repositorio, never()).salvar(any());
	}

	@Test
	void deveFalharQuandoOChamadoNaoExiste() {
		when(repositorio.buscarPorId(ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> mudarStatus.executar(ID, StatusChamado.EM_ATENDIMENTO))
				.isInstanceOf(ChamadoNaoEncontradoException.class)
				.hasMessageContaining("7");
	}
}
