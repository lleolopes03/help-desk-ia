package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.application.AbrirChamado;
import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AbrirChamadoRequest(
		@Schema(description = "Resumo do problema", example = "Impressora do financeiro parada")
		@NotBlank @Size(max = Chamado.TITULO_TAMANHO_MAXIMO) String titulo,
		@Schema(description = "Detalhes do problema", example = "A impressora não liga desde segunda-feira.")
		@NotBlank @Size(max = Chamado.DESCRICAO_TAMANHO_MAXIMO) String descricao,
		@NotNull CategoriaChamado categoria,
		@Schema(description = "Define o prazo de atendimento") @NotNull Urgencia urgencia) {

	AbrirChamado.Comando paraComando(Long solicitanteId) {
		return new AbrirChamado.Comando(titulo, descricao, categoria, urgencia, solicitanteId);
	}
}
