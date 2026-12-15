package br.com.helpdesk.usuario.application;

/** Porta: o caso de uso não sabe qual algoritmo protege a senha. */
public interface HashDeSenha {

	String gerar(String senha);

	boolean confere(String senha, String hash);
}
