package br.com.helpdesk.chamado.application;

public class ChamadoNaoEncontradoException extends RuntimeException {

	public ChamadoNaoEncontradoException(Long id) {
		super("Chamado " + id + " não encontrado");
	}
}
