package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListarChamados {

	public static final int TAMANHO_MAXIMO_PAGINA = 100;

	private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Direction.DESC, "criadoEm");

	private final ChamadoRepository repositorio;

	public ListarChamados(ChamadoRepository repositorio) {
		this.repositorio = repositorio;
	}

	@Transactional(readOnly = true)
	public Page<Chamado> executar(Acesso acesso, StatusChamado status, int pagina, int tamanho) {
		return repositorio.listar(status, acesso.restricaoDeSolicitante(),
				PageRequest.of(pagina, tamanho, MAIS_RECENTES_PRIMEIRO));
	}
}
