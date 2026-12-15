package br.com.helpdesk.ia.application;

import br.com.helpdesk.chamado.domain.Chamado;

/** Porta separada da classificação: quem só resume não precisa conhecer quem classifica. */
public interface ResumidorDeChamado {

	/**
	 * Resume o chamado e o histórico de status.
	 *
	 * @throws FalhaDaIaException se não houver um resumo confiável
	 */
	String resumir(Chamado chamado);
}
