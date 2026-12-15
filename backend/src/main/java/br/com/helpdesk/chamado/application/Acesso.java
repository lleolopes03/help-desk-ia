package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.Chamado;

/**
 * Quem está pedindo e o que pode enxergar. O módulo de chamados não conhece perfis: só precisa saber
 * se a pessoa vê tudo ou apenas o que abriu.
 */
public record Acesso(Long usuarioId, boolean veTodos) {

	public boolean podeVer(Chamado chamado) {
		return veTodos || usuarioId.equals(chamado.getSolicitanteId());
	}

	/** Id do solicitante a filtrar, ou nulo quando não há restrição. */
	Long restricaoDeSolicitante() {
		return veTodos ? null : usuarioId;
	}
}
