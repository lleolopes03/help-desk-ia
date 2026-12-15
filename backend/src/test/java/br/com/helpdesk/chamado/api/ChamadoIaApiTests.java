package br.com.helpdesk.chamado.api;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.helpdesk.IntegracaoApiBase;
import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import br.com.helpdesk.usuario.domain.Perfil;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** Classificação e resumo pela API, com a IA simulada (ver {@link br.com.helpdesk.IaSimulada}). */
class ChamadoIaApiTests extends IntegracaoApiBase {

	private String cliente;
	private String atendente;

	@BeforeEach
	void criarUsuarios() {
		cliente = tokenDe(Perfil.CLIENTE, "cliente@empresa.com");
		atendente = tokenDe(Perfil.ATENDENTE, "atendente@empresa.com");
	}

	private ResponseEntity<Map> abrirSemClassificacao() {
		return post("/chamados", cliente, Map.of("titulo", "Rede caiu", "descricao", "Sala 3 sem internet."));
	}

	// ---- classificação ao abrir ----

	@Test
	void deveClassificarPelaIaQuandoOClienteNaoInformaCategoriaEUrgencia() {
		ia.classificarComo(CategoriaChamado.INCIDENTE, Urgencia.CRITICA);

		ResponseEntity<Map> resposta = abrirSemClassificacao();

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(resposta.getBody()).containsEntry("categoria", "INCIDENTE")
				.containsEntry("urgencia", "CRITICA").containsEntry("origemClassificacao", "IA");
	}

	@Test
	void deveAbrirAguardandoClassificacaoManualQuandoAIaEstaForaDoAr() {
		ResponseEntity<Map> resposta = abrirSemClassificacao();

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(resposta.getBody()).containsEntry("status", "ABERTO")
				.containsEntry("origemClassificacao", "AGUARDANDO_MANUAL");
	}

	@Test
	void naoDeveConsultarAIaQuandoOClienteInformaCategoriaEUrgencia() {
		ResponseEntity<Map> resposta = post("/chamados", cliente, Map.of("titulo", "t", "descricao", "d",
				"categoria", "DUVIDA", "urgencia", "BAIXA"));

		assertThat(resposta.getBody()).containsEntry("origemClassificacao", "INFORMADA");
		assertThat(ia.consultas()).isZero();
	}

	// ---- correção da classificação ----

	@Test
	void atendentePodeCorrigirAClassificacao() {
		Object id = abrirSemClassificacao().getBody().get("id");

		ResponseEntity<Map> resposta = patch("/chamados/" + id + "/classificacao", atendente,
				Map.of("categoria", "SOLICITACAO", "urgencia", "BAIXA"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(resposta.getBody()).containsEntry("categoria", "SOLICITACAO")
				.containsEntry("urgencia", "BAIXA").containsEntry("origemClassificacao", "MANUAL");
	}

	@Test
	void clienteNaoPodeCorrigirAClassificacao() {
		Object id = abrirSemClassificacao().getBody().get("id");

		ResponseEntity<Map> resposta = patch("/chamados/" + id + "/classificacao", cliente,
				Map.of("categoria", "SOLICITACAO", "urgencia", "BAIXA"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
	}

	@Test
	void corrigirSemLoginRetorna401() {
		assertThat(patch("/chamados/1/classificacao", null, Map.of("categoria", "DUVIDA", "urgencia", "BAIXA"))
				.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void corrigirComValorInvalidoRetorna400() {
		Object id = abrirSemClassificacao().getBody().get("id");

		ResponseEntity<Map> resposta = patch("/chamados/" + id + "/classificacao", atendente,
				Map.of("categoria", "HARDWARE", "urgencia", "BAIXA"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
	}

	@Test
	void corrigirChamadoFechadoRetorna409() {
		Object id = abrirSemClassificacao().getBody().get("id");
		for (String status : new String[] { "EM_ATENDIMENTO", "RESOLVIDO", "FECHADO" }) {
			patch("/chamados/" + id + "/status", atendente, Map.of("status", status));
		}

		ResponseEntity<Map> resposta = patch("/chamados/" + id + "/classificacao", atendente,
				Map.of("categoria", "DUVIDA", "urgencia", "BAIXA"));

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
	}

	@Test
	void corrigirChamadoInexistenteRetorna404() {
		assertThat(patch("/chamados/999/classificacao", atendente, Map.of("categoria", "DUVIDA", "urgencia", "BAIXA"))
				.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
	}

	// ---- resumo ----

	@Test
	void atendentePodePedirResumoEEleFicaGravadoNoChamado() {
		Object id = abrirSemClassificacao().getBody().get("id");
		ia.resumirComo("Rede caiu na sala 3.");

		ResponseEntity<Map> resposta = post("/chamados/" + id + "/resumo", atendente, null);

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(resposta.getBody()).containsEntry("resumo", "Rede caiu na sala 3.");
		assertThat(resposta.getBody().get("resumidoEm")).isNotNull();
		assertThat(get("/chamados/" + id, atendente).getBody()).containsEntry("resumo", "Rede caiu na sala 3.");
	}

	@Test
	void resumoComIaForaDoArRetorna503SemGravarNada() {
		Object id = abrirSemClassificacao().getBody().get("id");

		ResponseEntity<Map> resposta = post("/chamados/" + id + "/resumo", atendente, null);

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
		assertThat(resposta.getBody()).containsEntry("title", "IA indisponível");
		assertThat(get("/chamados/" + id, atendente).getBody().get("resumo")).isNull();
	}

	@Test
	void clienteNaoPodePedirResumo() {
		Object id = abrirSemClassificacao().getBody().get("id");
		ia.resumirComo("x");

		assertThat(post("/chamados/" + id + "/resumo", cliente, null).getStatusCode())
				.isEqualTo(HttpStatus.FORBIDDEN);
	}

	@Test
	void resumoDeChamadoInexistenteRetorna404() {
		ia.resumirComo("x");

		assertThat(post("/chamados/999/resumo", atendente, null).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
	}
}
