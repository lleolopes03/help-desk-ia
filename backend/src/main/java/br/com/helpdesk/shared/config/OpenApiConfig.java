package br.com.helpdesk.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

	@Bean
	OpenAPI helpDeskOpenApi() {
		return new OpenAPI().info(new Info()
				.title("Help Desk API")
				.version("v1")
				.description("Sistema de chamados para pequenas empresas."));
	}
}
