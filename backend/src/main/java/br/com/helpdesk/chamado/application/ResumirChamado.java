package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.ia.application.ResumidorDeChamado;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

/**
 * A IA é chamada fora de transação (pode demorar). Por isso o chamado é lido de novo na hora de
 * gravar: se alguém mudou o status enquanto a IA pensava, essa mudança não é sobrescrita.
 */
@Service
public class ResumirChamado {

	private final ChamadoRepository repositorio;
	private final ResumidorDeChamado resumidor;
	private final TransactionOperations transacao;
	private final Clock relogio;

	public ResumirChamado(ChamadoRepository repositorio, ResumidorDeChamado resumidor,
			TransactionOperations transacao, Clock relogio) {
		this.repositorio = repositorio;
		this.resumidor = resumidor;
		this.transacao = transacao;
		this.relogio = relogio;
	}

	public Chamado executar(Long id) {
		String resumo = resumidor.resumir(buscar(id));
		return transacao.execute(status -> {
			Chamado atual = buscar(id);
			atual.registrarResumo(resumo, relogio.instant());
			return repositorio.salvar(atual);
		});
	}

	private Chamado buscar(Long id) {
		return repositorio.buscarPorId(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));
	}
}
