package br.com.helpdesk.chamado.domain;

public class TransicaoInvalidaException extends RuntimeException {

	public TransicaoInvalidaException(StatusChamado origem, StatusChamado destino) {
		super("Transição de status não permitida: " + origem + " -> " + destino);
	}
}
