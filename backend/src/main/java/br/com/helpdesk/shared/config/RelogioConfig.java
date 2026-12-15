package br.com.helpdesk.shared.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** O relógio é injetado para os casos de uso poderem ser testados com um instante fixo. */
@Configuration
class RelogioConfig {

	@Bean
	Clock relogio() {
		return Clock.systemUTC();
	}
}
