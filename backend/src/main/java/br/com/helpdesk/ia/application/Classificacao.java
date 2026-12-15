package br.com.helpdesk.ia.application;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Urgencia;

/** Resultado de uma classificação: já validado, nunca com campo nulo. */
public record Classificacao(CategoriaChamado categoria, Urgencia urgencia) {
}
