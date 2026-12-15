package br.com.helpdesk;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Troca a IA real pela simulada em todos os testes de integração. */
@TestConfiguration(proxyBeanMethods = false)
public class IaSimuladaConfiguration {

	@Bean
	@Primary
	IaSimulada iaSimulada() {
		return new IaSimulada();
	}
}
