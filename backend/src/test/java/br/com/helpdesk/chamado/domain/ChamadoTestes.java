package br.com.helpdesk.chamado.domain;

import java.time.Instant;

/** Construtores de dados compartilhados pelos testes do domínio. */
final class ChamadoTestes {

	static final Instant ABERTURA = Instant.parse("2026-01-10T09:00:00Z");
	static final Long SOLICITANTE = 1L;

	private ChamadoTestes() {
	}

	static Chamado chamadoAberto() {
		return chamadoAberto(Urgencia.MEDIA);
	}

	static Chamado chamadoAberto(Urgencia urgencia) {
		return Chamado.abrir("Impressora parada", "A impressora do financeiro não liga.",
				CategoriaChamado.INCIDENTE, urgencia, SOLICITANTE, ABERTURA);
	}

	/** Leva o chamado ao status desejado pelo caminho válido mais curto. */
	static Chamado chamadoEm(StatusChamado status) {
		Chamado chamado = chamadoAberto();
		Instant agora = ABERTURA.plusSeconds(60);
		if (status == StatusChamado.ABERTO) {
			return chamado;
		}
		chamado.atender(agora);
		if (status == StatusChamado.EM_ATENDIMENTO) {
			return chamado;
		}
		chamado.resolver(agora);
		if (status == StatusChamado.RESOLVIDO) {
			return chamado;
		}
		chamado.fechar(agora);
		return chamado;
	}
}
