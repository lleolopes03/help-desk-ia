package br.com.helpdesk.chamado.infrastructure;

import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ChamadoJpaRepository extends JpaRepository<Chamado, Long> {

	@EntityGraph(attributePaths = "historico")
	Optional<Chamado> findComHistoricoById(Long id);

	@Query("""
			select c from Chamado c
			where (:status is null or c.status = :status)
			  and (:solicitanteId is null or c.solicitanteId = :solicitanteId)
			""")
	Page<Chamado> listar(@Param("status") StatusChamado status, @Param("solicitanteId") Long solicitanteId,
			Pageable paginacao);
}
