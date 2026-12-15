package br.com.helpdesk.usuario.api;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.helpdesk.IntegracaoApiBase;
import br.com.helpdesk.usuario.domain.Perfil;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@SuppressWarnings("unchecked")
class SegurancaApiTests extends IntegracaoApiBase {

	@Autowired
	private JwtEncoder jwtEncoder;

	@Autowired
	private JdbcTemplate jdbc;

	private static final Map<String, Object> CHAMADO = Map.of("titulo", "Sem rede", "descricao", "Sala 3",
			"categoria", "INCIDENTE", "urgencia", "ALTA");

	private Object abrirChamado(String token) {
		return post("/chamados", token, CHAMADO).getBody().get("id");
	}

	private String tokenCom(JwtEncoder codificador, Instant emitidoEm, Instant expiraEm) {
		JwtClaimsSet claims = JwtClaimsSet.builder().subject("1").issuedAt(emitidoEm).expiresAt(expiraEm)
				.claim("perfil", "ADMIN").build();
		return codificador.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();
	}

	// ---- 401: sem login ----

	@Test
	void deveRetornar401SemTokenEmRotaProtegida() {
		ResponseEntity<Map> resposta = get("/chamados", null);

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(resposta.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.isTrue();
		assertThat(resposta.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo("Bearer");
		assertThat(resposta.getBody()).containsEntry("status", 401);
	}

	@Test
	void deveRetornar401SemTokenEmTodasAsRotasDeChamado() {
		assertThat(post("/chamados", null, CHAMADO).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(get("/chamados/1", null).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(patch("/chamados/1/status", null, Map.of("status", "RESOLVIDO")).getStatusCode())
				.isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(post("/usuarios", null, Map.of()).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void deveRetornar401ComTokenMalformado() {
		assertThat(get("/chamados", "isto-nao-e-um-jwt").getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void deveRetornar401ComTokenAdulterado() {
		String token = tokenDe(Perfil.CLIENTE, "cliente@empresa.com");
		int meio = token.length() - 10;
		char trocado = token.charAt(meio) == 'A' ? 'B' : 'A';
		String adulterado = token.substring(0, meio) + trocado + token.substring(meio + 1);

		assertThat(get("/chamados", adulterado).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void deveRetornar401ComTokenExpirado() {
		Instant agora = Instant.now();
		String expirado = tokenCom(jwtEncoder, agora.minus(2, ChronoUnit.HOURS), agora.minus(1, ChronoUnit.HOURS));

		assertThat(get("/chamados", expirado).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void deveRetornar401ComTokenAssinadoComOutraChave() {
		JwtEncoder outraChave = new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(
				"outra-chave-que-o-servidor-desconhece".getBytes(StandardCharsets.UTF_8), "HmacSHA256")));
		Instant agora = Instant.now();
		String falso = tokenCom(outraChave, agora, agora.plus(1, ChronoUnit.HOURS));

		assertThat(get("/chamados", falso).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	// ---- 403: sem permissão ----

	@Test
	void deveRetornar403QuandoClienteTentaMudarStatus() {
		String cliente = tokenDe(Perfil.CLIENTE, "cliente@empresa.com");
		Object id = abrirChamado(cliente);

		ResponseEntity<Map> resposta = patch("/chamados/" + id + "/status", cliente, Map.of("status", "EM_ATENDIMENTO"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
		assertThat(resposta.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.isTrue();
		assertThat(resposta.getBody()).containsEntry("title", "Acesso negado");
		assertThat(get("/chamados/" + id, cliente).getBody().get("status")).isEqualTo("ABERTO");
	}

	@Test
	void deveRetornar403QuandoNaoAdminTentaCriarUsuario() {
		Map<String, Object> novo = Map.of("nome", "Novo", "email", "novo@empresa.com", "senha", SENHA,
				"perfil", "ATENDENTE");

		assertThat(post("/usuarios", tokenDe(Perfil.CLIENTE, "cliente@empresa.com"), novo).getStatusCode())
				.isEqualTo(HttpStatus.FORBIDDEN);
		assertThat(post("/usuarios", tokenDe(Perfil.ATENDENTE, "atendente@empresa.com"), novo).getStatusCode())
				.isEqualTo(HttpStatus.FORBIDDEN);
	}

	// ---- 200/201: acesso permitido ----

	@Test
	void atendenteDeveMudarStatusDeChamadoDeCliente() {
		String cliente = tokenDe(Perfil.CLIENTE, "cliente@empresa.com");
		String atendente = tokenDe(Perfil.ATENDENTE, "atendente@empresa.com");
		Object id = abrirChamado(cliente);

		ResponseEntity<Map> resposta = patch("/chamados/" + id + "/status", atendente,
				Map.of("status", "EM_ATENDIMENTO"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(resposta.getBody().get("status")).isEqualTo("EM_ATENDIMENTO");
	}

	@Test
	void adminDeveMudarStatusEVerTodosOsChamados() {
		String cliente = tokenDe(Perfil.CLIENTE, "cliente@empresa.com");
		String admin = tokenDe(Perfil.ADMIN, "admin@empresa.com");
		Object id = abrirChamado(cliente);

		assertThat(patch("/chamados/" + id + "/status", admin, Map.of("status", "EM_ATENDIMENTO")).getStatusCode())
				.isEqualTo(HttpStatus.OK);
		assertThat((List<?>) get("/chamados", admin).getBody().get("conteudo")).hasSize(1);
	}

	@Test
	void adminDeveCriarAtendenteQueEntraEMudaStatus() {
		String admin = tokenDe(Perfil.ADMIN, "admin@empresa.com");
		String cliente = tokenDe(Perfil.CLIENTE, "cliente@empresa.com");
		Object id = abrirChamado(cliente);

		ResponseEntity<Map> criado = post("/usuarios", admin, Map.of("nome", "Joana", "email", "joana@empresa.com",
				"senha", SENHA, "perfil", "ATENDENTE"));
		String tokenDaJoana = login("joana@empresa.com", SENHA);

		assertThat(criado.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(criado.getBody()).containsEntry("perfil", "ATENDENTE");
		assertThat(patch("/chamados/" + id + "/status", tokenDaJoana, Map.of("status", "EM_ATENDIMENTO"))
				.getStatusCode()).isEqualTo(HttpStatus.OK);
	}

	@Test
	void rotasPublicasDevemResponderSemToken() {
		assertThat(getTexto("/actuator/health").getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(getTexto("/v3/api-docs").getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(getTexto("/swagger-ui/index.html").getStatusCode()).isEqualTo(HttpStatus.OK);
	}

	// ---- cada cliente enxerga só o que é seu ----

	@Test
	void clienteDeveVerSomenteOsProprios_E_AtendenteVeTodos() {
		String ana = tokenDe(Perfil.CLIENTE, "ana@empresa.com");
		String bia = tokenDe(Perfil.CLIENTE, "bia@empresa.com");
		String atendente = tokenDe(Perfil.ATENDENTE, "atendente@empresa.com");
		Object chamadoDaAna = abrirChamado(ana);
		abrirChamado(bia);
		abrirChamado(bia);

		assertThat((List<?>) get("/chamados", ana).getBody().get("conteudo")).hasSize(1);
		assertThat((List<?>) get("/chamados", bia).getBody().get("conteudo")).hasSize(2);
		assertThat((List<?>) get("/chamados", atendente).getBody().get("conteudo")).hasSize(3);
		assertThat(get("/chamados/" + chamadoDaAna, atendente).getStatusCode()).isEqualTo(HttpStatus.OK);
	}

	@Test
	void clienteNaoDeveDetalharChamadoDeOutroClienteERecebe404() {
		String ana = tokenDe(Perfil.CLIENTE, "ana@empresa.com");
		String bia = tokenDe(Perfil.CLIENTE, "bia@empresa.com");
		Object chamadoDaAna = abrirChamado(ana);

		assertThat(get("/chamados/" + chamadoDaAna, bia).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(get("/chamados/" + chamadoDaAna, ana).getStatusCode()).isEqualTo(HttpStatus.OK);
	}

	@Test
	void filtroDeStatusDoClienteNaoDeveExporChamadosDeOutros() {
		String ana = tokenDe(Perfil.CLIENTE, "ana@empresa.com");
		String bia = tokenDe(Perfil.CLIENTE, "bia@empresa.com");
		abrirChamado(bia);

		assertThat((List<?>) get("/chamados?status=ABERTO", ana).getBody().get("conteudo")).isEmpty();
	}

	// ---- cadastro e login ----

	@Test
	void deveCadastrarClienteSemExporSenhaNemHash() {
		ResponseEntity<Map> resposta = post("/auth/cadastro", null,
				Map.of("nome", "Maria", "email", "Maria@Empresa.com", "senha", SENHA));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(resposta.getBody()).containsEntry("email", "maria@empresa.com").containsEntry("perfil", "CLIENTE")
				.doesNotContainKeys("senha", "senhaHash");
		String hashNoBanco = jdbc.queryForObject("select senha_hash from usuario where email = 'maria@empresa.com'",
				String.class);
		assertThat(hashNoBanco).startsWith("$2").isNotEqualTo(SENHA);
	}

	@Test
	void cadastroPublicoNaoDevePermitirEscolherPerfil() {
		ResponseEntity<Map> resposta = post("/auth/cadastro", null,
				Map.of("nome", "Espertinho", "email", "esperto@empresa.com", "senha", SENHA, "perfil", "ADMIN"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(resposta.getBody()).containsEntry("perfil", "CLIENTE");
	}

	@Test
	void deveRetornar409ParaEmailJaCadastradoIgnorandoMaiusculas() {
		post("/auth/cadastro", null, Map.of("nome", "Maria", "email", "maria@empresa.com", "senha", SENHA));

		ResponseEntity<Map> resposta = post("/auth/cadastro", null,
				Map.of("nome", "Outra", "email", "MARIA@empresa.com", "senha", SENHA));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
	}

	@Test
	void deveRetornar400ParaCadastroInvalido() {
		assertThat(post("/auth/cadastro", null, Map.of("nome", "M", "email", "nao-e-email", "senha", SENHA))
				.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(post("/auth/cadastro", null, Map.of("nome", "M", "email", "m@empresa.com", "senha", "curta"))
				.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(post("/auth/cadastro", null, Map.of("nome", " ", "email", "m@empresa.com", "senha", SENHA))
				.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
	}

	@Test
	void deveFazerLoginEDevolverTokenBearerComExpiracao() {
		post("/auth/cadastro", null, Map.of("nome", "Maria", "email", "maria@empresa.com", "senha", SENHA));

		ResponseEntity<Map> resposta = post("/auth/login", null, Map.of("email", "MARIA@empresa.com", "senha", SENHA));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(resposta.getBody()).containsEntry("tipo", "Bearer");
		assertThat((String) resposta.getBody().get("token")).isNotBlank();
		assertThat(Instant.parse((String) resposta.getBody().get("expiraEm"))).isAfter(Instant.now());
	}

	@Test
	void deveRetornar401ComMesmaMensagemParaSenhaErradaEEmailInexistente() {
		post("/auth/cadastro", null, Map.of("nome", "Maria", "email", "maria@empresa.com", "senha", SENHA));

		ResponseEntity<Map> senhaErrada = post("/auth/login", null,
				Map.of("email", "maria@empresa.com", "senha", "senha-errada-123"));
		ResponseEntity<Map> emailInexistente = post("/auth/login", null,
				Map.of("email", "ninguem@empresa.com", "senha", SENHA));

		assertThat(senhaErrada.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(emailInexistente.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(senhaErrada.getBody().get("detail")).isEqualTo(emailInexistente.getBody().get("detail"));
	}

	@Test
	void deveRetornar400ParaLoginSemCampos() {
		assertThat(post("/auth/login", null, Map.of("email", "maria@empresa.com")).getStatusCode())
				.isEqualTo(HttpStatus.BAD_REQUEST);
	}
}
