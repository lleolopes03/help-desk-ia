package br.com.helpdesk.ia.infrastructure;

/**
 * O texto do chamado é digitado por qualquer cliente, então vai ao modelo como dado entre marcas
 * que as instruções do sistema nomeiam. O {@code <} é escapado para que ninguém feche a marca
 * por conta própria e escreva instruções do lado de fora dela.
 */
final class DadosDoUsuario {

	static final String ABRE = "<chamado>";
	static final String FECHA = "</chamado>";

	private DadosDoUsuario() {
	}

	static String isolar(String conteudo) {
		return ABRE + "\n" + conteudo.replace("<", "&lt;") + "\n" + FECHA;
	}
}
