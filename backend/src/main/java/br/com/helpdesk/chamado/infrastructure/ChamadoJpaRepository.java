package br.com.helpdesk.chamado.infrastructure;

import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface ChamadoJpaRepository extends JpaRepository<Chamado, Long> {

	@EntityGraph(attributePaths = "historico")
	Optional<Chamado> findComHistoricoById(Long id);

	Page<Chamado> findByStatus(StatusChamado status, Pageable paginacao);
}
