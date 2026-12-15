package br.com.helpdesk.usuario.application;

/** Mensagem única para email inexistente e senha errada: não revela quais emails existem. */
public class CredenciaisInvalidasException extends RuntimeException {

	public CredenciaisInvalidasException() {
		super("Email ou senha inválidos");
	}
}
