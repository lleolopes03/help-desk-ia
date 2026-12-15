package br.com.helpdesk.usuario.application;

public class EmailJaCadastradoException extends RuntimeException {

	public EmailJaCadastradoException() {
		super("Já existe um usuário com este email");
	}
}
