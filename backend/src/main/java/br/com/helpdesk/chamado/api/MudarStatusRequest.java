package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.domain.StatusChamado;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record MudarStatusRequest(
		@Schema(description = "Status de destino. Transições permitidas: ABERTO→EM_ATENDIMENTO, "
				+ "EM_ATENDIMENTO→RESOLVIDO, RESOLVIDO→FECHADO e RESOLVIDO→EM_ATENDIMENTO (reabertura).")
		@NotNull StatusChamado status) {
}
