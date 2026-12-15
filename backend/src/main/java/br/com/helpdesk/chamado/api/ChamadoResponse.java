package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.OrigemClassificacao;
import br.com.helpdesk.chamado.domain.StatusChamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import java.time.Instant;
import java.util.List;

public record ChamadoResponse(Long id, String titulo, String descricao, CategoriaChamado categoria,
		Urgencia urgencia, OrigemClassificacao origemClassificacao, StatusChamado status, Long solicitanteId,
		Instant criadoEm, Instant atualizadoEm, Instant prazoAtendimento, String resumo, Instant resumidoEm,
		List<HistoricoStatusResponse> historico) {

	static ChamadoResponse de(Chamado chamado) {
		return new ChamadoResponse(chamado.getId(), chamado.getTitulo(), chamado.getDescricao(),
				chamado.getCategoria(), chamado.getUrgencia(), chamado.getOrigemClassificacao(), chamado.getStatus(),
				chamado.getSolicitanteId(), chamado.getCriadoEm(), chamado.getAtualizadoEm(),
				chamado.getPrazoAtendimento(), chamado.getResumo(), chamado.getResumidoEm(),
				chamado.getHistorico().stream().map(HistoricoStatusResponse::de).toList());
	}
}
