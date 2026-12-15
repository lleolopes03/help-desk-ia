package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.OrigemClassificacao;
import br.com.helpdesk.chamado.domain.StatusChamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import java.time.Instant;

/** Versão enxuta para listagens: sem descrição nem histórico. */
public record ChamadoResumoResponse(Long id, String titulo, CategoriaChamado categoria, Urgencia urgencia,
		OrigemClassificacao origemClassificacao, StatusChamado status, Instant criadoEm, Instant prazoAtendimento) {

	static ChamadoResumoResponse de(Chamado chamado) {
		return new ChamadoResumoResponse(chamado.getId(), chamado.getTitulo(), chamado.getCategoria(),
				chamado.getUrgencia(), chamado.getOrigemClassificacao(), chamado.getStatus(), chamado.getCriadoEm(),
				chamado.getPrazoAtendimento());
	}
}
