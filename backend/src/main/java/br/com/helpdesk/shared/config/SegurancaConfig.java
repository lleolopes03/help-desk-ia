package br.com.helpdesk.shared.config;

import br.com.helpdesk.usuario.domain.Perfil;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(JwtProperties.class)
class SegurancaConfig {

	private static final String[] ROTAS_PUBLICAS = {
			"/auth/**", "/actuator/health", "/actuator/health/**",
			"/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**" };

	/**
	 * CSRF desligado e sessão sem estado: a autenticação é um token no header Authorization,
	 * que o navegador não anexa sozinho, então não há o que forjar entre sites.
	 */
	@Bean
	SecurityFilterChain filtros(HttpSecurity http,
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolvedorDeErros) throws Exception {
		http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(rotas -> rotas
						.requestMatchers(ROTAS_PUBLICAS).permitAll()
						.requestMatchers(HttpMethod.PATCH, "/chamados/*/status")
								.hasAnyRole(Perfil.ATENDENTE.name(), Perfil.ADMIN.name())
						.requestMatchers(HttpMethod.PATCH, "/chamados/*/classificacao")
								.hasAnyRole(Perfil.ATENDENTE.name(), Perfil.ADMIN.name())
						.requestMatchers(HttpMethod.POST, "/chamados/*/resumo")
								.hasAnyRole(Perfil.ATENDENTE.name(), Perfil.ADMIN.name())
						.requestMatchers(HttpMethod.POST, "/usuarios").hasRole(Perfil.ADMIN.name())
						.anyRequest().authenticated())
				.oauth2ResourceServer(oauth -> oauth
						.jwt(jwt -> jwt.jwtAuthenticationConverter(conversorDePerfil()))
						// 401 e 403 passam pelo ApiExceptionHandler, para saírem como ProblemDetail.
						.authenticationEntryPoint((req, res, ex) -> resolvedorDeErros.resolveException(req, res, null, ex))
						.accessDeniedHandler((req, res, ex) -> resolvedorDeErros.resolveException(req, res, null, ex)));
		return http.build();
	}

	private JwtAuthenticationConverter conversorDePerfil() {
		JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
		autoridades.setAuthoritiesClaimName(JwtClaims.PERFIL);
		autoridades.setAuthorityPrefix("ROLE_");
		JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
		conversor.setJwtGrantedAuthoritiesConverter(autoridades);
		return conversor;
	}

	@Bean
	JwtEncoder jwtEncoder(JwtProperties propriedades) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(chave(propriedades)));
	}

	@Bean
	JwtDecoder jwtDecoder(JwtProperties propriedades) {
		return NimbusJwtDecoder.withSecretKey(chave(propriedades)).macAlgorithm(MacAlgorithm.HS256).build();
	}

	private SecretKey chave(JwtProperties propriedades) {
		return new SecretKeySpec(propriedades.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
	}
}
