package br.com.helpdesk.chamado.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ChamadoClassificacaoTest {

	private static final Instant ABERTURA = Instant.parse("2026-02-01T10:00:00Z");
	private static final Instant DEPOIS = ABERTURA.plusSeconds(7200);

	private Chamado chamado() {
		return Chamado.abrir("Sem rede", "Sala 3", CategoriaChamado.OUTROS, Urgencia.MEDIA,
				OrigemClassificacao.AGUARDANDO_MANUAL, 1L, ABERTURA);
	}

	@Test
	void chamadoAbertoSemOrigemExplicitaNasceInformado() {
		Chamado chamado = Chamado.abrir("t", "d", CategoriaChamado.DUVIDA, Urgencia.BAIXA, 1L, ABERTURA);

		assertThat(chamado.getOrigemClassificacao()).isEqualTo(OrigemClassificacao.INFORMADA);
	}

	@Test
	void deveReclassificarRecalculandoOPrazoAPartirDaAbertura() {
		Chamado chamado = chamado();

		chamado.classificar(CategoriaChamado.INCIDENTE, Urgencia.CRITICA, OrigemClassificacao.MANUAL, DEPOIS);

		assertThat(chamado.getCategoria()).isEqualTo(CategoriaChamado.INCIDENTE);
		assertThat(chamado.getUrgencia()).isEqualTo(Urgencia.CRITICA);
		assertThat(chamado.getOrigemClassificacao()).isEqualTo(OrigemClassificacao.MANUAL);
		assertThat(chamado.getPrazoAtendimento()).isEqualTo(ABERTURA.plus(Urgencia.CRITICA.prazo()));
		assertThat(chamado.getAtualizadoEm()).isEqualTo(DEPOIS);
	}

	@Test
	void deveReclassificarChamadoEmAtendimentoEResolvido() {
		Chamado chamado = chamado();
		chamado.atender(ABERTURA.plusSeconds(60));
		chamado.resolver(ABERTURA.plusSeconds(120));

		chamado.classificar(CategoriaChamado.DUVIDA, Urgencia.BAIXA, OrigemClassificacao.MANUAL, DEPOIS);

		assertThat(chamado.getUrgencia()).isEqualTo(Urgencia.BAIXA);
	}

	@Test
	void deveRecusarReclassificarChamadoFechadoSemAlterarNada() {
		Chamado chamado = chamado();
		chamado.atender(ABERTURA.plusSeconds(60));
		chamado.resolver(ABERTURA.plusSeconds(120));
		chamado.fechar(ABERTURA.plusSeconds(180));

		assertThatThrownBy(() -> chamado.classificar(CategoriaChamado.INCIDENTE, Urgencia.CRITICA,
				OrigemClassificacao.MANUAL, DEPOIS)).isInstanceOf(ClassificacaoNaoPermitidaException.class);
		assertThat(chamado.getCategoria()).isEqualTo(CategoriaChamado.OUTROS);
		assertThat(chamado.getUrgencia()).isEqualTo(Urgencia.MEDIA);
	}

	@Test
	void deveRecusarArgumentosNulosNaClassificacao() {
		Chamado chamado = chamado();

		assertThatThrownBy(() -> chamado.classificar(null, Urgencia.ALTA, OrigemClassificacao.MANUAL, DEPOIS))
				.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> chamado.classificar(CategoriaChamado.DUVIDA, null, OrigemClassificacao.MANUAL, DEPOIS))
				.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> chamado.classificar(CategoriaChamado.DUVIDA, Urgencia.ALTA, null, DEPOIS))
				.isInstanceOf(NullPointerException.class);
	}

	@Test
	void deveGuardarOResumoComSeuInstante() {
		Chamado chamado = chamado();

		chamado.registrarResumo("  Rede caiu.  ", DEPOIS);

		assertThat(chamado.getResumo()).isEqualTo("Rede caiu.");
		assertThat(chamado.getResumidoEm()).isEqualTo(DEPOIS);
	}

	@Test
	void deveRecusarResumoVazioOuGrandeDemais() {
		Chamado chamado = chamado();

		assertThatThrownBy(() -> chamado.registrarResumo(" ", DEPOIS)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> chamado.registrarResumo("x".repeat(Chamado.RESUMO_TAMANHO_MAXIMO + 1), DEPOIS))
				.isInstanceOf(IllegalArgumentException.class);
		assertThat(chamado.getResumo()).isNull();
	}
}
