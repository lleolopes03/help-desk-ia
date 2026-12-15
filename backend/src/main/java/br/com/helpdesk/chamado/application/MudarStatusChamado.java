package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import br.com.helpdesk.chamado.domain.TransicaoInvalidaException;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.function.BiConsumer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MudarStatusChamado {

	/**
	 * Traduz o status pedido na ação do domínio. Não há entrada para ABERTO porque nenhum
	 * status leva a ele: pedir ABERTO é uma transição inválida, como qualquer outra.
	 */
	private static final Map<StatusChamado, BiConsumer<Chamado, Instant>> ACOES = Map.of(
			StatusChamado.EM_ATENDIMENTO, Chamado::atender,
			StatusChamado.RESOLVIDO, Chamado::resolver,
			StatusChamado.FECHADO, Chamado::fechar);

	private final ChamadoRepository repositorio;
	private final Clock relogio;

	public MudarStatusChamado(ChamadoRepository repositorio, Clock relogio) {
		this.repositorio = repositorio;
		this.relogio = relogio;
	}

	@Transactional
	public Chamado executar(Long id, StatusChamado destino) {
		Chamado chamado = repositorio.buscarPorId(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));
		BiConsumer<Chamado, Instant> acao = ACOES.get(destino);
		if (acao == null) {
			throw new TransicaoInvalidaException(chamado.getStatus(), destino);
		}
		acao.accept(chamado, relogio.instant());
		return repositorio.salvar(chamado);
	}
}
