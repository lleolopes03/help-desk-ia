package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.OrigemClassificacao;
import br.com.helpdesk.chamado.domain.Urgencia;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CorrigirClassificacao {

	private final ChamadoRepository repositorio;
	private final Clock relogio;

	public CorrigirClassificacao(ChamadoRepository repositorio, Clock relogio) {
		this.repositorio = repositorio;
		this.relogio = relogio;
	}

	@Transactional
	public Chamado executar(Long id, CategoriaChamado categoria, Urgencia urgencia) {
		Chamado chamado = repositorio.buscarPorId(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));
		chamado.classificar(categoria, urgencia, OrigemClassificacao.MANUAL, relogio.instant());
		return repositorio.salvar(chamado);
	}
}
