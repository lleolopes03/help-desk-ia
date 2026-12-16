package br.com.helpdesk.ia.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.helpdesk.ia.application.FalhaDaIaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

class IaConfigTest {

	private final ChatModel modelo = mock(ChatModel.class);

	private ClassificadorClaude classificadorCom(String chave) {
		when(modelo.getOptions()).thenReturn(ChatOptions.builder().build());
		return new ClassificadorClaude(new IaConfig().chatClient(ChatClient.builder(modelo), chave));
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "  " })
	void semChaveNadaDeveSerEnviadoAoModelo(String chave) {
		ClassificadorClaude classificador = classificadorCom(chave);

		assertThatThrownBy(() -> classificador.classificar("t", "d")).isInstanceOf(FalhaDaIaException.class);

		verify(modelo, never()).call(any(Prompt.class));
	}

	@Test
	void comChaveAChamadaDeveChegarAoModelo() {
		ClassificadorClaude classificador = classificadorCom("chave-de-teste");

		// O modelo simulado não devolve resposta: interessa só que ele foi chamado.
		assertThatThrownBy(() -> classificador.classificar("t", "d")).isInstanceOf(FalhaDaIaException.class);

		verify(modelo).call(any(Prompt.class));
	}
}
