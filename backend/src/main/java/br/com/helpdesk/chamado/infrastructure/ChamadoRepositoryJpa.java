package br.com.helpdesk.chamado.infrastructure;

import br.com.helpdesk.chamado.application.ChamadoRepository;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
class ChamadoRepositoryJpa implements ChamadoRepository {

	private final ChamadoJpaRepository jpa;

	ChamadoRepositoryJpa(ChamadoJpaRepository jpa) {
		this.jpa = jpa;
	}

	@Override
	public Chamado salvar(Chamado chamado) {
		return jpa.save(chamado);
	}

	@Override
	public Optional<Chamado> buscarPorId(Long id) {
		return jpa.findComHistoricoById(id);
	}

	@Override
	public Page<Chamado> listar(StatusChamado status, Pageable paginacao) {
		return status == null ? jpa.findAll(paginacao) : jpa.findByStatus(status, paginacao);
	}
}
