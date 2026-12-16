package br.com.helpdesk.ia.infrastructure;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class IaConfig {

	@Bean
	ChatClient chatClient(ChatClient.Builder construtor, @Value("${ANTHROPIC_API_KEY:}") String chave) {
		if (chave.isBlank()) {
			construtor.defaultAdvisors(new BloqueioSemChave());
		}
		return construtor.build();
	}
}
