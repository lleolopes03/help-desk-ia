package br.com.helpdesk.shared.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** O segredo vem do ambiente e não tem valor padrão: sem ele, ou com ele curto, a aplicação não sobe. */
@Validated
@ConfigurationProperties("app.jwt")
public record JwtProperties(
		@NotBlank @Size(min = JwtProperties.SEGREDO_TAMANHO_MINIMO) String secret,
		@NotNull Duration expiracao) {

	/** HS256 exige chave de ao menos 256 bits (32 bytes). */
	static final int SEGREDO_TAMANHO_MINIMO = 32;
}
