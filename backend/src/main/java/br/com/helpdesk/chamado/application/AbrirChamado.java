package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AbrirChamado {

	public record Comando(String titulo, String descricao, CategoriaChamado categoria, Urgencia urgencia,
			Long solicitanteId) {
	}

	private final ChamadoRepository repositorio;
	private final Clock relogio;

	public AbrirChamado(ChamadoRepository repositorio, Clock relogio) {
		this.repositorio = repositorio;
		this.relogio = relogio;
	}

	@Transactional
	public Chamado executar(Comando comando) {
		Chamado chamado = Chamado.abrir(comando.titulo(), comando.descricao(), comando.categoria(),
				comando.urgencia(), comando.solicitanteId(), relogio.instant());
		return repositorio.salvar(chamado);
	}
}
