package br.com.helpdesk.chamado.domain;

public class ClassificacaoNaoPermitidaException extends RuntimeException {

	public ClassificacaoNaoPermitidaException(StatusChamado status) {
		super("Chamado " + status + " não pode ser reclassificado.");
	}
}
