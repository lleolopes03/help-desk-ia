package br.com.helpdesk.chamado.domain;

import static br.com.helpdesk.chamado.domain.ChamadoTestes.ABERTURA;
import static br.com.helpdesk.chamado.domain.ChamadoTestes.SOLICITANTE;
import static br.com.helpdesk.chamado.domain.ChamadoTestes.chamadoAberto;
import static br.com.helpdesk.chamado.domain.ChamadoTestes.chamadoEm;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ChamadoTest {

	private static final Instant DEPOIS = ABERTURA.plusSeconds(3600);

	private record Acao(String nome, StatusChamado destino, BiConsumer<Chamado, Instant> executar) {
		@Override
		public String toString() {
			return nome;
		}
	}

	private static final List<Acao> ACOES = List.of(
			new Acao("atender", StatusChamado.EM_ATENDIMENTO, Chamado::atender),
			new Acao("resolver", StatusChamado.RESOLVIDO, Chamado::resolver),
			new Acao("fechar", StatusChamado.FECHADO, Chamado::fechar));

	// ---- criação ----

	@Test
	void deveAbrirChamadoComStatusAbertoEPrazoDaUrgencia() {
		Chamado chamado = chamadoAberto(Urgencia.CRITICA);

		assertThat(chamado.getStatus()).isEqualTo(StatusChamado.ABERTO);
		assertThat(chamado.getCriadoEm()).isEqualTo(ABERTURA);
		assertThat(chamado.getAtualizadoEm()).isEqualTo(ABERTURA);
		assertThat(chamado.getPrazoAtendimento()).isEqualTo(ABERTURA.plus(Urgencia.CRITICA.prazo()));
		assertThat(chamado.getHistorico()).isEmpty();
	}

	@Test
	void deveRemoverEspacosDasPontasDoTextoAoAbrir() {
		Chamado chamado = Chamado.abrir("  Sem rede  ", " Sala 3 sem internet ", CategoriaChamado.INCIDENTE,
				Urgencia.ALTA, SOLICITANTE, ABERTURA);

		assertThat(chamado.getTitulo()).isEqualTo("Sem rede");
		assertThat(chamado.getDescricao()).isEqualTo("Sala 3 sem internet");
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "   " })
	void deveRecusarTituloVazio(String titulo) {
		assertThatThrownBy(() -> Chamado.abrir(titulo, "descrição", CategoriaChamado.DUVIDA, Urgencia.BAIXA, SOLICITANTE, ABERTURA))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("título");
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "   " })
	void deveRecusarDescricaoVazia(String descricao) {
		assertThatThrownBy(() -> Chamado.abrir("título", descricao, CategoriaChamado.DUVIDA, Urgencia.BAIXA, SOLICITANTE, ABERTURA))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("descrição");
	}

	@Test
	void deveRecusarTextoMaiorQueOLimite() {
		String tituloLongo = "a".repeat(Chamado.TITULO_TAMANHO_MAXIMO + 1);
		String descricaoLonga = "a".repeat(Chamado.DESCRICAO_TAMANHO_MAXIMO + 1);

		assertThatThrownBy(() -> Chamado.abrir(tituloLongo, "d", CategoriaChamado.DUVIDA, Urgencia.BAIXA, SOLICITANTE, ABERTURA))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> Chamado.abrir("t", descricaoLonga, CategoriaChamado.DUVIDA, Urgencia.BAIXA, SOLICITANTE, ABERTURA))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void deveAceitarTextoNoLimiteExato() {
		Chamado chamado = Chamado.abrir("a".repeat(Chamado.TITULO_TAMANHO_MAXIMO),
				"a".repeat(Chamado.DESCRICAO_TAMANHO_MAXIMO), CategoriaChamado.DUVIDA, Urgencia.BAIXA, SOLICITANTE, ABERTURA);

		assertThat(chamado.getTitulo()).hasSize(Chamado.TITULO_TAMANHO_MAXIMO);
	}

	@Test
	void deveGuardarOSolicitanteEExigirQueExista() {
		assertThat(chamadoAberto().getSolicitanteId()).isEqualTo(SOLICITANTE);
		assertThatThrownBy(() -> Chamado.abrir("t", "d", CategoriaChamado.DUVIDA, Urgencia.BAIXA, null, ABERTURA))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("solicitante");
	}

	@Test
	void deveRecusarCategoriaUrgenciaOuInstanteNulos() {
		assertThatThrownBy(() -> Chamado.abrir("t", "d", null, Urgencia.BAIXA, SOLICITANTE, ABERTURA))
				.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> Chamado.abrir("t", "d", CategoriaChamado.DUVIDA, null, SOLICITANTE, ABERTURA))
				.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> Chamado.abrir("t", "d", CategoriaChamado.DUVIDA, Urgencia.BAIXA, SOLICITANTE, null))
				.isInstanceOf(NullPointerException.class);
	}

	// ---- transições válidas ----

	@Test
	void deveAtenderChamadoAberto() {
		Chamado chamado = chamadoAberto();

		chamado.atender(DEPOIS);

		assertThat(chamado.getStatus()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
		assertThat(chamado.getAtualizadoEm()).isEqualTo(DEPOIS);
		assertThat(chamado.getCriadoEm()).isEqualTo(ABERTURA);
	}

	@Test
	void deveResolverChamadoEmAtendimento() {
		Chamado chamado = chamadoEm(StatusChamado.EM_ATENDIMENTO);

		chamado.resolver(DEPOIS);

		assertThat(chamado.getStatus()).isEqualTo(StatusChamado.RESOLVIDO);
	}

	@Test
	void deveFecharChamadoResolvido() {
		Chamado chamado = chamadoEm(StatusChamado.RESOLVIDO);

		chamado.fechar(DEPOIS);

		assertThat(chamado.getStatus()).isEqualTo(StatusChamado.FECHADO);
	}

	@Test
	void deveReabrirChamadoResolvidoColocandoEmAtendimento() {
		Chamado chamado = chamadoEm(StatusChamado.RESOLVIDO);

		chamado.atender(DEPOIS);

		assertThat(chamado.getStatus()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
	}

	@Test
	void naoDeveAlterarOPrazoAoMudarDeStatus() {
		Chamado chamado = chamadoAberto(Urgencia.ALTA);
		Instant prazo = chamado.getPrazoAtendimento();

		chamado.atender(DEPOIS);
		chamado.resolver(DEPOIS);

		assertThat(chamado.getPrazoAtendimento()).isEqualTo(prazo);
	}

	// ---- transições inválidas ----

	static List<Arguments> transicoesInvalidas() {
		List<Arguments> casos = new ArrayList<>();
		for (StatusChamado origem : StatusChamado.values()) {
			for (Acao acao : ACOES) {
				if (!origem.podeIrPara(acao.destino())) {
					casos.add(Arguments.of(origem, acao));
				}
			}
		}
		return casos;
	}

	@ParameterizedTest(name = "{0} não pode {1}")
	@MethodSource("transicoesInvalidas")
	void deveRecusarTransicaoInvalidaSemAlterarOChamado(StatusChamado origem, Acao acao) {
		Chamado chamado = chamadoEm(origem);
		int tamanhoHistorico = chamado.getHistorico().size();
		Instant atualizadoEm = chamado.getAtualizadoEm();

		assertThatThrownBy(() -> acao.executar().accept(chamado, DEPOIS))
				.isInstanceOf(TransicaoInvalidaException.class)
				.hasMessageContaining(origem.name())
				.hasMessageContaining(acao.destino().name());

		assertThat(chamado.getStatus()).isEqualTo(origem);
		assertThat(chamado.getHistorico()).hasSize(tamanhoHistorico);
		assertThat(chamado.getAtualizadoEm()).isEqualTo(atualizadoEm);
	}

	@ParameterizedTest
	@EnumSource(StatusChamado.class)
	void deveRecusarInstanteNuloEmQualquerTransicao(StatusChamado origem) {
		Chamado chamado = chamadoEm(origem);

		assertThatThrownBy(() -> chamado.atender(null)).isInstanceOf(NullPointerException.class);
	}

	// ---- histórico ----

	@Test
	void deveRegistrarHistoricoNaOrdemDasMudancas() {
		Chamado chamado = chamadoAberto();
		Instant t1 = ABERTURA.plusSeconds(10);
		Instant t2 = ABERTURA.plusSeconds(20);
		Instant t3 = ABERTURA.plusSeconds(30);
		Instant t4 = ABERTURA.plusSeconds(40);

		chamado.atender(t1);
		chamado.resolver(t2);
		chamado.atender(t3); // reabertura
		chamado.resolver(t4);

		assertThat(chamado.getHistorico())
				.extracting(HistoricoStatus::getStatusAnterior, HistoricoStatus::getStatusNovo,
						HistoricoStatus::getAlteradoEm)
				.containsExactly(
						tuple(StatusChamado.ABERTO, StatusChamado.EM_ATENDIMENTO, t1),
						tuple(StatusChamado.EM_ATENDIMENTO, StatusChamado.RESOLVIDO, t2),
						tuple(StatusChamado.RESOLVIDO, StatusChamado.EM_ATENDIMENTO, t3),
						tuple(StatusChamado.EM_ATENDIMENTO, StatusChamado.RESOLVIDO, t4));
	}

	@Test
	void naoDevePermitirAlterarOHistoricoPorFora() {
		Chamado chamado = chamadoEm(StatusChamado.EM_ATENDIMENTO);

		assertThatThrownBy(() -> chamado.getHistorico().clear()).isInstanceOf(UnsupportedOperationException.class);
	}
}
