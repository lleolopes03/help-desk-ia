package br.com.helpdesk.chamado.domain;

/** De onde vieram a categoria e a urgência do chamado. */
public enum OrigemClassificacao {
	/** Quem abriu o chamado escolheu. */
	INFORMADA,
	/** A IA classificou ao abrir. */
	IA,
	/** A IA não respondeu; os valores são provisórios e um atendente precisa classificar. */
	AGUARDANDO_MANUAL,
	/** Um atendente classificou ou corrigiu. */
	MANUAL
}
