package br.com.helpdesk;

import br.com.helpdesk.usuario.application.CadastrarUsuario;
import br.com.helpdesk.usuario.domain.Perfil;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;

/**
 * Sobe a aplicação inteira contra um PostgreSQL real e fala HTTP de verdade com ela.
 * Cada teste começa com as tabelas vazias, para não depender da ordem de execução.
 */
@Import({ TestcontainersConfiguration.class, IaSimuladaConfiguration.class })
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class IntegracaoApiBase {

	protected static final String SENHA = "senha-segura-123";

	@LocalServerPort
	private int porta;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private CadastrarUsuario cadastrarUsuario;

	@Autowired
	protected IaSimulada ia;

	private RestClient cliente;

	@BeforeEach
	void prepararCliente() {
		ia.reiniciar();
		jdbc.execute("TRUNCATE TABLE historico_status, chamado, usuario RESTART IDENTITY");
		// Respostas de erro (4xx/5xx) são parte do contrato testado, então não devem virar exceção.
		cliente = RestClient.builder()
				.baseUrl("http://localhost:" + porta)
				.defaultStatusHandler(HttpStatusCode::isError, (requisicao, resposta) -> { })
				.build();
	}

	/** Cria o usuário direto pelo caso de uso (a API não cadastra ATENDENTE sem um ADMIN) e faz login. */
	protected String tokenDe(Perfil perfil, String email) {
		cadastrarUsuario.executar(new CadastrarUsuario.Comando("Usuário " + perfil, email, SENHA, perfil));
		return login(email, SENHA);
	}

	protected String login(String email, String senha) {
		ResponseEntity<Map> resposta = post("/auth/login", null, Map.of("email", email, "senha", senha));
		return (String) resposta.getBody().get("token");
	}

	protected ResponseEntity<Map> get(String caminho, String token) {
		return enviar(HttpMethod.GET, caminho, token, null);
	}

	protected ResponseEntity<Map> post(String caminho, String token, Object corpo) {
		return enviar(HttpMethod.POST, caminho, token, corpo);
	}

	protected ResponseEntity<Map> patch(String caminho, String token, Object corpo) {
		return enviar(HttpMethod.PATCH, caminho, token, corpo);
	}

	protected ResponseEntity<String> getTexto(String caminho) {
		return cliente.get().uri(caminho).retrieve().toEntity(String.class);
	}

	private ResponseEntity<Map> enviar(HttpMethod metodo, String caminho, String token, Object corpo) {
		RestClient.RequestBodySpec requisicao = cliente.method(metodo).uri(caminho);
		if (token != null) {
			requisicao.headers(cabecalhos -> cabecalhos.setBearerAuth(token));
		}
		if (corpo != null) {
			requisicao.contentType(MediaType.APPLICATION_JSON).body(corpo);
		}
		return requisicao.retrieve().toEntity(Map.class);
	}
}
