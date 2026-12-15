package br.com.helpdesk.ia.application;

/**
 * Qualquer motivo pelo qual a IA não entregou algo utilizável: rede, tempo esgotado, chave
 * recusada ou resposta fora do formato. Quem chama só precisa saber que não deu, não o porquê.
 */
public class FalhaDaIaException extends RuntimeException {

	public FalhaDaIaException(String mensagem) {
		super(mensagem);
	}

	public FalhaDaIaException(String mensagem, Throwable causa) {
		super(mensagem, causa);
	}
}
