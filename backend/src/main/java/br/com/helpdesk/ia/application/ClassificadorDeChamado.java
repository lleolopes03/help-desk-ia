package br.com.helpdesk.ia.application;

/** Porta para quem decide categoria e urgência a partir do texto do chamado. */
public interface ClassificadorDeChamado {

	/** @throws FalhaDaIaException se não houver uma classificação confiável */
	Classificacao classificar(String titulo, String descricao);
}
