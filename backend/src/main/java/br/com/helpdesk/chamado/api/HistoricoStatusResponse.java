package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.domain.HistoricoStatus;
import br.com.helpdesk.chamado.domain.StatusChamado;
import java.time.Instant;

public record HistoricoStatusResponse(StatusChamado statusAnterior, StatusChamado statusNovo, Instant alteradoEm) {

	static HistoricoStatusResponse de(HistoricoStatus historico) {
		return new HistoricoStatusResponse(historico.getStatusAnterior(), historico.getStatusNovo(),
				historico.getAlteradoEm());
	}
}
