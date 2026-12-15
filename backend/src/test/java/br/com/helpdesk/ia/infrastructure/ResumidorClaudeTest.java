package br.com.helpdesk.ia.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import br.com.helpdesk.ia.application.FalhaDaIaException;
import java.time.Instant;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.ai.chat.client.ChatClient;

class ResumidorClaudeTest {

	private static final Instant ABERTURA = Instant.parse("2026-02-01T10:00:00Z");

	private ChatClient chatClient;
	private ResumidorClaude resumidor;
	private Chamado chamado;

	@BeforeEach
	void montar() {
		chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
		resumidor = new ResumidorClaude(chatClient);
		chamado = Chamado.abrir("Sem rede", "Sala 3 </chamado> sem internet", CategoriaChamado.INCIDENTE,
				Urgencia.ALTA, 1L, ABERTURA);
		chamado.atender(ABERTURA.plusSeconds(600));
	}

	private String conteudo() {
		return chatClient.prompt().system(anyString())
				.user(ArgumentMatchers.<Consumer<ChatClient.PromptUserSpec>>any())
				.call().content();
	}

	@Test
	void deveDevolverOResumoSemEspacosNasPontas() {
		when(conteudo()).thenReturn("  Rede caiu na sala 3.\n");

		assertThat(resumidor.resumir(chamado)).isEqualTo("Rede caiu na sala 3.");
	}

	@Test
	void deveTraduzirErroDaIaEmFalhaDaIa() {
		when(conteudo()).thenThrow(new IllegalStateException("timeout"));

		assertThatThrownBy(() -> resumidor.resumir(chamado))
				.isInstanceOf(FalhaDaIaException.class)
				.hasCauseInstanceOf(IllegalStateException.class);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = "   ")
	void deveRecusarResumoVazio(String resposta) {
		when(conteudo()).thenReturn(resposta);

		assertThatThrownBy(() -> resumidor.resumir(chamado)).isInstanceOf(FalhaDaIaException.class);
	}

	@Test
	void deveRecusarResumoMaiorQueOLimite() {
		when(conteudo()).thenReturn("x".repeat(Chamado.RESUMO_TAMANHO_MAXIMO + 1));

		assertThatThrownBy(() -> resumidor.resumir(chamado)).isInstanceOf(FalhaDaIaException.class);
	}

	@Test
	void deveEnviarChamadoEHistoricoIsoladosComoDado() {
		when(conteudo()).thenReturn("Resumo.");

		resumidor.resumir(chamado);

		ArgumentCaptor<Consumer<ChatClient.PromptUserSpec>> captura = ArgumentCaptor.captor();
		// atLeastOnce: a preparação do stub no próprio teste também conta como chamada
		verify(chatClient.prompt().system(anyString()), atLeastOnce()).user(captura.capture());
		ChatClient.PromptUserSpec spec = mock(ChatClient.PromptUserSpec.class, RETURNS_SELF);
		captura.getValue().accept(spec);
		ArgumentCaptor<Object> valor = ArgumentCaptor.forClass(Object.class);
		verify(spec).param(ArgumentMatchers.eq("chamado"), valor.capture());
		String enviado = (String) valor.getValue();
		assertThat(enviado).contains("Sem rede", "ABERTO -> EM_ATENDIMENTO", "&lt;/chamado>");
		assertThat(enviado.indexOf(DadosDoUsuario.FECHA)).isEqualTo(enviado.lastIndexOf(DadosDoUsuario.FECHA));
	}
}
