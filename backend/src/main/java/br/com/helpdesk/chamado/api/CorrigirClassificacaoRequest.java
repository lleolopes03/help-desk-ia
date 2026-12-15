package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import jakarta.validation.constraints.NotNull;

public record CorrigirClassificacaoRequest(@NotNull CategoriaChamado categoria, @NotNull Urgencia urgencia) {
}
