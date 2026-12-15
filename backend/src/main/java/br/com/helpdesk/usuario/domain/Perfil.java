package br.com.helpdesk.usuario.domain;

public enum Perfil {

	CLIENTE(false),
	ATENDENTE(true),
	ADMIN(true);

	private final boolean atendeChamados;

	Perfil(boolean atendeChamados) {
		this.atendeChamados = atendeChamados;
	}

	/** Quem atende vê todos os chamados e muda status; o cliente só enxerga os próprios. */
	public boolean atendeChamados() {
		return atendeChamados;
	}
}
