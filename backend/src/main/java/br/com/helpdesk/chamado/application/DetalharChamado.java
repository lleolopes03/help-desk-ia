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

	@Transactional(readOnly = true)
	public Chamado executar(Long id) {
		return repositorio.buscarPorId(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));
	}
}
