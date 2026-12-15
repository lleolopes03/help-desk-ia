package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Porta de saída: o que os casos de uso precisam da persistência, e nada além disso. */
public interface ChamadoRepository {

	Chamado salvar(Chamado chamado);

	/** Já traz o histórico, pois a transação do caso de uso termina antes da conversão para DTO. */
	Optional<Chamado> buscarPorId(Long id);

	/** Parâmetro nulo significa "sem filtro". */
	Page<Chamado> listar(StatusChamado status, Long solicitanteId, Pageable paginacao);
}
