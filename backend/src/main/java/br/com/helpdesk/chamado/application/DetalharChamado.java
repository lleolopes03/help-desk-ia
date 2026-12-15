package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.Chamado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DetalharChamado {

	private final ChamadoRepository repositorio;

	public DetalharChamado(ChamadoRepository repositorio) {
		this.repositorio = repositorio;
	}

	/** Chamado de outra pessoa responde como inexistente, para não revelar que o id existe. */
	@Transactional(readOnly = true)
	public Chamado executar(Acesso acesso, Long id) {
		return repositorio.buscarPorId(id)
				.filter(acesso::podeVer)
				.orElseThrow(() -> new ChamadoNaoEncontradoException(id));
	}
}
