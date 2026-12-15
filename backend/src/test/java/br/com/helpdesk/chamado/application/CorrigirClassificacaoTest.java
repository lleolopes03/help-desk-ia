package br.com.helpdesk.chamado.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.ClassificacaoNaoPermitidaException;
import br.com.helpdesk.chamado.domain.OrigemClassificacao;
import br.com.helpdesk.chamado.domain.Urgencia;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CorrigirClassificacaoTest {

	private static final Instant ABERTURA = Instant.parse("2026-02-01T10:00:00Z");
	private static final Instant AGORA = ABERTURA.plusSeconds(3600);

	@Mock
	private ChamadoRepository repositorio;

	private CorrigirClassificacao corrigir;

	@BeforeEach
	void montar() {
		corrigir = new CorrigirClassificacao(repositorio, Clock.fixed(AGORA, ZoneOffset.UTC));
	}

	private Chamado chamadoAguardando() {
		return Chamado.abrir("Sem rede", "Sala 3", CategoriaChamado.OUTROS, Urgencia.MEDIA,
				OrigemClassificacao.AGUARDANDO_MANUAL, 1L, ABERTURA);
	}

	@Test
	void deveCorrigirMarcarComoManualESalvar() {
		Chamado chamado = chamadoAguardando();
		when(repositorio.buscarPorId(7L)).thenReturn(Optional.of(chamado));
		when(repositorio.salvar(chamado)).thenReturn(chamado);

		Chamado resultado = corrigir.executar(7L, CategoriaChamado.INCIDENTE, Urgencia.CRITICA);

		assertThat(resultado.getCategoria()).isEqualTo(CategoriaChamado.INCIDENTE);
		assertThat(resultado.getUrgencia()).isEqualTo(Urgencia.CRITICA);
		assertThat(resultado.getOrigemClassificacao()).isEqualTo(OrigemClassificacao.MANUAL);
		verify(repositorio).salvar(chamado);
	}

	@Test
	void deveFalharQuandoOChamadoNaoExiste() {
		when(repositorio.buscarPorId(7L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> corrigir.executar(7L, CategoriaChamado.INCIDENTE, Urgencia.ALTA))
				.isInstanceOf(ChamadoNaoEncontradoException.class);
		verify(repositorio, never()).salvar(any());
	}

	@Test
	void naoDeveSalvarQuandoODominioRecusa() {
		Chamado chamado = chamadoAguardando();
		chamado.atender(ABERTURA.plusSeconds(60));
		chamado.resolver(ABERTURA.plusSeconds(120));
		chamado.fechar(ABERTURA.plusSeconds(180));
		when(repositorio.buscarPorId(7L)).thenReturn(Optional.of(chamado));

		assertThatThrownBy(() -> corrigir.executar(7L, CategoriaChamado.INCIDENTE, Urgencia.ALTA))
				.isInstanceOf(ClassificacaoNaoPermitidaException.class);
		verify(repositorio, never()).salvar(any());
	}
}
