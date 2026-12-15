package br.com.helpdesk.chamado.api;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.helpdesk.TestcontainersConfiguration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;

// Sobe a aplicação inteira contra um PostgreSQL real e fala HTTP de verdade com ela.
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChamadoApiTests {

	@LocalServerPort
	private int porta;

	@Autowired
	private JdbcTemplate jdbc;

	private RestClient cliente;

	@BeforeEach
	void prepararCliente() {
		jdbc.execute("TRUNCATE TABLE historico_status, chamado RESTART IDENTITY");
		// Respostas de erro (4xx/5xx) são parte do contrato testado, então não devem virar exceção.
		cliente = RestClient.builder()
				.baseUrl("http://localhost:" + porta)
				.defaultStatusHandler(HttpStatusCode::isError, (requisicao, resposta) -> { })
				.build();
	}

	// ---- helpers ----

	private ResponseEntity<Map> post(String caminho, Object corpo) {
		return cliente.post().uri(caminho).contentType(MediaType.APPLICATION_JSON).body(corpo)
				.retrieve().toEntity(Map.class);
	}

	private ResponseEntity<Map> patchStatus(Object id, String status) {
		return cliente.patch().uri("/chamados/{id}/status", id).contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("status", status)).retrieve().toEntity(Map.class);
	}

	private ResponseEntity<Map> get(String caminho, Object... variaveis) {
		return cliente.get().uri(caminho, variaveis).retrieve().toEntity(Map.class);
	}

	private Map<String, Object> corpoValido() {
		return Map.of("titulo", "Impressora parada", "descricao", "Não liga desde segunda.",
				"categoria", "INCIDENTE", "urgencia", "ALTA");
	}

	private Object abrirChamado() {
		return post("/chamados", corpoValido()).getBody().get("id");
	}

	// ---- abrir e detalhar ----

	@Test
	void deveAbrirChamadoRetornando201ELocation() {
		ResponseEntity<Map> resposta = post("/chamados", corpoValido());

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		Map<?, ?> corpo = resposta.getBody();
		assertThat(corpo.get("status")).isEqualTo("ABERTO");
		assertThat(corpo.get("prazoAtendimento")).isNotNull();
		assertThat((List<?>) corpo.get("historico")).isEmpty();
		assertThat(resposta.getHeaders().getLocation().getPath()).isEqualTo("/chamados/" + corpo.get("id"));
	}

	@Test
	void deveDetalharChamadoComHistorico() {
		Object id = abrirChamado();
		patchStatus(id, "EM_ATENDIMENTO");

		ResponseEntity<Map> resposta = get("/chamados/{id}", id);

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(resposta.getBody().get("status")).isEqualTo("EM_ATENDIMENTO");
		List<Map<String, Object>> historico = (List<Map<String, Object>>) resposta.getBody().get("historico");
		assertThat(historico).hasSize(1);
		assertThat(historico.get(0)).containsEntry("statusAnterior", "ABERTO")
				.containsEntry("statusNovo", "EM_ATENDIMENTO");
	}

	@Test
	void deveRetornar404ParaChamadoInexistente() {
		ResponseEntity<Map> resposta = get("/chamados/{id}", 999);

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(resposta.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.isTrue();
		assertThat(resposta.getBody()).containsEntry("title", "Chamado não encontrado");
	}

	// ---- validação ----

	@Test
	void deveRetornar400ComErrosPorCampoQuandoDadosInvalidos() {
		ResponseEntity<Map> resposta = post("/chamados",
				Map.of("titulo", " ", "descricao", "d", "categoria", "INCIDENTE", "urgencia", "ALTA"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		Map<String, Object> erros = (Map<String, Object>) resposta.getBody().get("erros");
		assertThat(erros).containsKey("titulo");
	}

	@Test
	void deveRetornar400QuandoTituloExcedeOLimite() {
		ResponseEntity<Map> resposta = post("/chamados",
				Map.of("titulo", "a".repeat(121), "descricao", "d", "categoria", "INCIDENTE", "urgencia", "ALTA"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
	}

	@Test
	void deveRetornar400QuandoEnumDoCorpoEhDesconhecido() {
		ResponseEntity<Map> resposta = post("/chamados",
				Map.of("titulo", "t", "descricao", "d", "categoria", "INCIDENTE", "urgencia", "URGENTISSIMA"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
	}

	@Test
	void deveRetornar400QuandoCamposObrigatoriosFaltam() {
		ResponseEntity<Map> resposta = post("/chamados", Map.of("titulo", "t"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		Map<String, Object> erros = (Map<String, Object>) resposta.getBody().get("erros");
		assertThat(erros).containsKeys("descricao", "categoria", "urgencia");
	}

	// ---- listagem ----

	@Test
	void devePaginarAListagem() {
		abrirChamado();
		abrirChamado();
		abrirChamado();

		Map<String, Object> corpo = get("/chamados?page=0&size=2").getBody();

		assertThat((List<?>) corpo.get("conteudo")).hasSize(2);
		assertThat(corpo).containsEntry("totalElementos", 3).containsEntry("totalPaginas", 2)
				.containsEntry("tamanho", 2).containsEntry("pagina", 0);
	}

	@Test
	void deveFiltrarListagemPorStatus() {
		Object atendido = abrirChamado();
		abrirChamado();
		patchStatus(atendido, "EM_ATENDIMENTO");

		Map<String, Object> corpo = get("/chamados?status=EM_ATENDIMENTO").getBody();

		List<Map<String, Object>> itens = (List<Map<String, Object>>) corpo.get("conteudo");
		assertThat(itens).hasSize(1);
		assertThat(itens.get(0)).containsEntry("status", "EM_ATENDIMENTO").containsEntry("id", atendido);
	}

	@Test
	void deveListarOsMaisRecentesPrimeiro() {
		Object primeiro = abrirChamado();
		Object segundo = abrirChamado();

		List<Map<String, Object>> itens = (List<Map<String, Object>>) get("/chamados").getBody().get("conteudo");

		assertThat(itens).extracting(item -> item.get("id")).containsExactly(segundo, primeiro);
	}

	@Test
	void deveRetornar400ParaParametrosDeListagemInvalidos() {
		assertThat(get("/chamados?status=INEXISTENTE").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(get("/chamados?size=101").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(get("/chamados?size=0").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(get("/chamados?page=-1").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
	}

	// ---- mudança de status ----

	@Test
	void deveCumprirOCicloCompletoEAReabertura() {
		Object id = abrirChamado();

		assertThat(patchStatus(id, "EM_ATENDIMENTO").getBody().get("status")).isEqualTo("EM_ATENDIMENTO");
		assertThat(patchStatus(id, "RESOLVIDO").getBody().get("status")).isEqualTo("RESOLVIDO");
		assertThat(patchStatus(id, "EM_ATENDIMENTO").getBody().get("status")).isEqualTo("EM_ATENDIMENTO");
		patchStatus(id, "RESOLVIDO");
		ResponseEntity<Map> fechado = patchStatus(id, "FECHADO");

		assertThat(fechado.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat((List<?>) fechado.getBody().get("historico")).hasSize(5);
	}

	@Test
	void deveRetornar409ParaTransicaoInvalida() {
		Object id = abrirChamado();

		ResponseEntity<Map> resposta = patchStatus(id, "FECHADO");

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		assertThat(resposta.getBody()).containsEntry("title", "Transição de status inválida");
		assertThat(get("/chamados/{id}", id).getBody().get("status")).isEqualTo("ABERTO");
	}

	@Test
	void deveRetornar404AoMudarStatusDeChamadoInexistente() {
		assertThat(patchStatus(999, "EM_ATENDIMENTO").getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
	}

	@Test
	void deveRetornar400QuandoOStatusDoCorpoEhInvalidoOuAusente() {
		Object id = abrirChamado();

		assertThat(patchStatus(id, "VOANDO").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		ResponseEntity<Map> semStatus = cliente.patch().uri("/chamados/{id}/status", id)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of()).retrieve().toEntity(Map.class);
		assertThat(semStatus.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
	}

	// ---- documentação ----

	@Test
	void deveExporADocumentacaoOpenApiESwaggerUi() {
		ResponseEntity<String> api = cliente.get().uri("/v3/api-docs").retrieve().toEntity(String.class);
		ResponseEntity<String> ui = cliente.get().uri("/swagger-ui/index.html").retrieve().toEntity(String.class);

		assertThat(api.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(api.getBody()).contains("/chamados", "/chamados/{id}/status");
		assertThat(ui.getStatusCode()).isEqualTo(HttpStatus.OK);
	}
}
