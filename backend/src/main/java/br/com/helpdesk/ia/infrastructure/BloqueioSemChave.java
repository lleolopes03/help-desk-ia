package br.com.helpdesk.ia.infrastructure;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.core.Ordered;

/**
 * Interrompe a chamada antes de ela sair da máquina. Sem chave a API recusaria de qualquer forma,
 * mas só depois de já ter recebido o texto do chamado.
 */
class BloqueioSemChave implements CallAdvisor {

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest requisicao, CallAdvisorChain cadeia) {
		throw new IllegalStateException("ANTHROPIC_API_KEY não configurada");
	}

	@Override
	public String getName() {
		return getClass().getSimpleName();
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}
}
