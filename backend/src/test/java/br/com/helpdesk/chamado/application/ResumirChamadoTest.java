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
import br.com.helpdesk.chamado.domain.Urgencia;
import br.com.helpdesk.ia.application.FalhaDaIaException;
import br.com.helpdesk.ia.application.ResumidorDeChamado;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionOperations;

@ExtendWith(MockitoExtension.class)
class ResumirChamadoTest {

	private static final Instant ABERTURA = Instant.parse("2026-02-01T10:00:00Z");
	private static final Instant AGORA = ABERTURA.plusSeconds(3600);

	@Mock
	private ChamadoRepository repositorio;

	@Mock
	private ResumidorDeChamado resumidor;

	private ResumirChamado resumir;

	@BeforeEach
	void montar() {
		resumir = new ResumirChamado(repositorio, resumidor, TransactionOperations.withoutTransaction(),
				Clock.fixed(AGORA, ZoneOffset.UTC));
	}

	private Chamado chamado() {
		return Chamado.abrir("Sem rede", "Sala 3", CategoriaChamado.INCIDENTE, Urgencia.ALTA, 1L, ABERTURA);
	}

	@Test
	void deveGravarOResumoDaIaNoChamado() {
		Chamado chamado = chamado();
		when(repositorio.buscarPorId(7L)).thenReturn(Optional.of(chamado));
		when(resumidor.resumir(chamado)).thenReturn("Rede caiu na sala 3.");
		when(repositorio.salvar(chamado)).thenReturn(chamado);

		Chamado resultado = resumir.executar(7L);

		assertThat(resultado.getResumo()).isEqualTo("Rede caiu na sala 3.");
		assertThat(resultado.getResumidoEm()).isEqualTo(AGORA);
		verify(repositorio).salvar(chamado);
	}

	@Test
	void naoDeveSobrescreverMudancaFeitaEnquantoAIaPensava() {
		Chamado antes = chamado();
		Chamado depois = chamado();
		depois.atender(ABERTURA.plusSeconds(60));
		when(repositorio.buscarPorId(7L)).thenReturn(Optional.of(antes), Optional.of(depois));
		when(resumidor.resumir(antes)).thenReturn("Resumo.");
		when(repositorio.salvar(depois)).thenReturn(depois);

		Chamado resultado = resumir.executar(7L);

		assertThat(resultado).isSameAs(depois);
		assertThat(resultado.getStatus()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
		assertThat(resultado.getResumo()).isEqualTo("Resumo.");
	}

	@Test
	void deveFalharQuandoOChamadoNaoExiste() {
		when(repositorio.buscarPorId(7L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> resumir.executar(7L)).isInstanceOf(ChamadoNaoEncontradoException.class);
	}

	@Test
	void devePropagarAFalhaDaIaSemGravarNada() {
		Chamado chamado = chamado();
		when(repositorio.buscarPorId(7L)).thenReturn(Optional.of(chamado));
		when(resumidor.resumir(chamado)).thenThrow(new FalhaDaIaException("fora do ar"));

		assertThatThrownBy(() -> resumir.executar(7L)).isInstanceOf(FalhaDaIaException.class);
		verify(repositorio, never()).salvar(any());
		assertThat(chamado.getResumo()).isNull();
	}
}
