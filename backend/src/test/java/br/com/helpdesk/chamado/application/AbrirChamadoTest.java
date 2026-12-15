package br.com.helpdesk.chamado.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.OrigemClassificacao;
import br.com.helpdesk.chamado.domain.StatusChamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import br.com.helpdesk.ia.application.Classificacao;
import br.com.helpdesk.ia.application.ClassificadorDeChamado;
import br.com.helpdesk.ia.application.FalhaDaIaException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbrirChamadoTest {

	private static final Instant AGORA = Instant.parse("2026-02-01T10:00:00Z");

	@Mock
	private ChamadoRepository repositorio;

	@Mock
	private ClassificadorDeChamado classificador;

	private AbrirChamado abrirChamado;

	@BeforeEach
	void montar() {
		abrirChamado = new AbrirChamado(repositorio, classificador, Clock.fixed(AGORA, ZoneOffset.UTC));
	}

	private Chamado abrir(CategoriaChamado categoria, Urgencia urgencia) {
		when(repositorio.salvar(any(Chamado.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
		return abrirChamado.executar(new AbrirChamado.Comando("Sem rede", "Sala 3", categoria, urgencia, 5L));
	}

	@Test
	void deveSalvarChamadoAbertoComPrazoDaUrgenciaInformada() {
		Chamado resultado = abrir(CategoriaChamado.INCIDENTE, Urgencia.ALTA);

		verify(repositorio).salvar(resultado);
		assertThat(resultado.getStatus()).isEqualTo(StatusChamado.ABERTO);
		assertThat(resultado.getSolicitanteId()).isEqualTo(5L);
		assertThat(resultado.getCriadoEm()).isEqualTo(AGORA);
		assertThat(resultado.getPrazoAtendimento()).isEqualTo(AGORA.plus(Urgencia.ALTA.prazo()));
	}

	@Test
	void naoDeveConsultarAIaQuandoOClienteInformouCategoriaEUrgencia() {
		Chamado resultado = abrir(CategoriaChamado.DUVIDA, Urgencia.BAIXA);

		verifyNoInteractions(classificador);
		assertThat(resultado.getOrigemClassificacao()).isEqualTo(OrigemClassificacao.INFORMADA);
	}

	@Test
	void deveUsarAClassificacaoDaIaQuandoOClienteNaoInformou() {
		when(classificador.classificar("Sem rede", "Sala 3"))
				.thenReturn(new Classificacao(CategoriaChamado.INCIDENTE, Urgencia.CRITICA));

		Chamado resultado = abrir(null, null);

		assertThat(resultado.getCategoria()).isEqualTo(CategoriaChamado.INCIDENTE);
		assertThat(resultado.getUrgencia()).isEqualTo(Urgencia.CRITICA);
		assertThat(resultado.getOrigemClassificacao()).isEqualTo(OrigemClassificacao.IA);
		assertThat(resultado.getPrazoAtendimento()).isEqualTo(AGORA.plus(Urgencia.CRITICA.prazo()));
	}

	@Test
	void deveManterOQueOClienteInformouEDeixarAIaCompletarOResto() {
		when(classificador.classificar(anyString(), anyString()))
				.thenReturn(new Classificacao(CategoriaChamado.SOLICITACAO, Urgencia.CRITICA));

		Chamado resultado = abrir(CategoriaChamado.DUVIDA, null);

		assertThat(resultado.getCategoria()).isEqualTo(CategoriaChamado.DUVIDA);
		assertThat(resultado.getUrgencia()).isEqualTo(Urgencia.CRITICA);
		assertThat(resultado.getOrigemClassificacao()).isEqualTo(OrigemClassificacao.IA);
	}

	@Test
	void deveAbrirAguardandoClassificacaoManualQuandoAIaFalha() {
		when(classificador.classificar(anyString(), anyString())).thenThrow(new FalhaDaIaException("fora do ar"));

		Chamado resultado = abrir(null, null);

		verify(repositorio).salvar(resultado);
		assertThat(resultado.getStatus()).isEqualTo(StatusChamado.ABERTO);
		assertThat(resultado.getOrigemClassificacao()).isEqualTo(OrigemClassificacao.AGUARDANDO_MANUAL);
		assertThat(resultado.getCategoria()).isEqualTo(AbrirChamado.CATEGORIA_PROVISORIA);
		assertThat(resultado.getUrgencia()).isEqualTo(AbrirChamado.URGENCIA_PROVISORIA);
	}

	@Test
	void deveManterOQueOClienteInformouQuandoAIaFalha() {
		when(classificador.classificar(anyString(), anyString())).thenThrow(new FalhaDaIaException("fora do ar"));

		Chamado resultado = abrir(null, Urgencia.ALTA);

		assertThat(resultado.getUrgencia()).isEqualTo(Urgencia.ALTA);
		assertThat(resultado.getCategoria()).isEqualTo(AbrirChamado.CATEGORIA_PROVISORIA);
		assertThat(resultado.getOrigemClassificacao()).isEqualTo(OrigemClassificacao.AGUARDANDO_MANUAL);
	}

	@Test
	void naoDeveSalvarSeOsDadosDoChamadoForemInvalidos() {
		when(classificador.classificar(anyString(), anyString())).thenThrow(new FalhaDaIaException("fora do ar"));

		// o domínio recusa título vazio mesmo quando a IA falha
		assertThatThrownBy(() -> abrirChamado.executar(new AbrirChamado.Comando(" ", "Sala 3", null, null, 5L)))
				.isInstanceOf(IllegalArgumentException.class);

		verify(repositorio, never()).salvar(any());
	}
}
