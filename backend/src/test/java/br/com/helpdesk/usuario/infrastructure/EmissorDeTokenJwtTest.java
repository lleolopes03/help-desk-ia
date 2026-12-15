package br.com.helpdesk.usuario.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.helpdesk.shared.config.JwtClaims;
import br.com.helpdesk.shared.config.JwtProperties;
import br.com.helpdesk.usuario.application.TokenAcesso;
import br.com.helpdesk.usuario.domain.Perfil;
import br.com.helpdesk.usuario.domain.Usuario;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;

class EmissorDeTokenJwtTest {

	private static final SecretKey CHAVE = new SecretKeySpec(
			"chave-de-teste-com-mais-de-32-bytes!!".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
	private static final Duration EXPIRACAO = Duration.ofMinutes(30);

	// O decoder valida a expiração contra o relógio real, então o instante emitido precisa ser "agora".
	private final Instant agora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
	private final EmissorDeTokenJwt emissor = new EmissorDeTokenJwt(new NimbusJwtEncoder(new ImmutableSecret<>(CHAVE)),
			new JwtProperties("ignorado-aqui", EXPIRACAO), Clock.fixed(agora, ZoneOffset.UTC));
	private final NimbusJwtDecoder decodificador = NimbusJwtDecoder.withSecretKey(CHAVE)
			.macAlgorithm(MacAlgorithm.HS256).build();

	@Test
	void deveEmitirTokenComIdPerfilEExpiracao() {
		Usuario usuario = Usuario.criar("Joao", "joao@empresa.com", "HASH", Perfil.ATENDENTE, agora);
		ReflectionTestUtils.setField(usuario, "id", 42L);

		TokenAcesso token = emissor.emitir(usuario);

		Jwt jwt = decodificador.decode(token.valor());
		assertThat(jwt.getSubject()).isEqualTo("42");
		assertThat(jwt.getClaimAsString(JwtClaims.PERFIL)).isEqualTo("ATENDENTE");
		assertThat(jwt.getIssuedAt()).isEqualTo(agora);
		assertThat(jwt.getExpiresAt()).isEqualTo(agora.plus(EXPIRACAO));
		assertThat(token.expiraEm()).isEqualTo(agora.plus(EXPIRACAO));
	}

	@Test
	void naoDeveGuardarSenhaNemEmailNoToken() {
		Usuario usuario = Usuario.criar("Joao", "joao@empresa.com", "HASH-SECRETO", Perfil.CLIENTE, agora);
		ReflectionTestUtils.setField(usuario, "id", 1L);

		Jwt jwt = decodificador.decode(emissor.emitir(usuario).valor());

		assertThat(jwt.getClaims().toString()).doesNotContain("HASH-SECRETO").doesNotContain("joao@empresa.com");
	}
}
