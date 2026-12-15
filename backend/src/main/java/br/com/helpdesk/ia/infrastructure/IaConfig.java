package br.com.helpdesk.ia.infrastructure;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class IaConfig {

	@Bean
	ChatClient chatClient(ChatClient.Builder construtor) {
		return construtor.build();
	}
}
