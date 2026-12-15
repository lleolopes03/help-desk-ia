package br.com.helpdesk;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import br.com.helpdesk.ia.application.Classificacao;
import br.com.helpdesk.ia.application.ClassificadorDeChamado;
import br.com.helpdesk.ia.application.FalhaDaIaException;
import br.com.helpdesk.ia.application.ResumidorDeChamado;

/** IA de mentira para os testes de integração: responde o que o teste mandar, sem rede e sem custo. */
public class IaSimulada implements ClassificadorDeChamado, ResumidorDeChamado {

	private volatile Classificacao classificacao;
	private volatile String resumo;
	private volatile int consultas;

	public void reiniciar() {
		classificacao = null;
		resumo = null;
		consultas = 0;
	}

	public void classificarComo(CategoriaChamado categoria, Urgencia urgencia) {
		classificacao = new Classificacao(categoria, urgencia);
	}

	public void resumirComo(String texto) {
		resumo = texto;
	}

	public int consultas() {
		return consultas;
	}

	@Override
	public Classificacao classificar(String titulo, String descricao) {
		consultas++;
		if (classificacao == null) {
			throw new FalhaDaIaException("IA simulada fora do ar");
		}
		return classificacao;
	}

	@Override
	public String resumir(Chamado chamado) {
		consultas++;
		if (resumo == null) {
			throw new FalhaDaIaException("IA simulada fora do ar");
		}
		return resumo;
	}
}
