package br.com.helpdesk;

import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	private static final int BYTES_DO_SEGREDO = 48;

	@Bean
	@ServiceConnection
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer(DockerImageName.parse("postgres:17"));
	}

	/** Segredo novo a cada execução: nenhum segredo, nem de teste, fica escrito no repositório. */
	@Bean
	DynamicPropertyRegistrar segredoJwtDeTeste() {
		byte[] bytes = new byte[BYTES_DO_SEGREDO];
		new SecureRandom().nextBytes(bytes);
		String segredo = Base64.getEncoder().encodeToString(bytes);
		return registro -> registro.add("app.jwt.secret", () -> segredo);
	}
}
