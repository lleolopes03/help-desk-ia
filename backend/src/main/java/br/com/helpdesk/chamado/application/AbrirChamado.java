package br.com.helpdesk.chamado.application;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.OrigemClassificacao;
import br.com.helpdesk.chamado.domain.Urgencia;
import br.com.helpdesk.ia.application.Classificacao;
import br.com.helpdesk.ia.application.ClassificadorDeChamado;
import br.com.helpdesk.ia.application.FalhaDaIaException;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Sem {@code @Transactional} de propósito: a chamada à IA pode durar segundos e não deve segurar
 * uma conexão do banco. O chamado é gravado de uma vez só, já com a classificação decidida.
 */
@Service
public class AbrirChamado {

	/** Valores provisórios (o chamado exige os dois) enquanto um atendente não classifica. */
	static final CategoriaChamado CATEGORIA_PROVISORIA = CategoriaChamado.OUTROS;
	static final Urgencia URGENCIA_PROVISORIA = Urgencia.MEDIA;

	private static final Logger LOG = LoggerFactory.getLogger(AbrirChamado.class);

	/** Categoria e urgência são opcionais: o que faltar, a IA completa. */
	public record Comando(String titulo, String descricao, CategoriaChamado categoria, Urgencia urgencia,
			Long solicitanteId) {
	}

	private record Decisao(CategoriaChamado categoria, Urgencia urgencia, OrigemClassificacao origem) {
	}

	private final ChamadoRepository repositorio;
	private final ClassificadorDeChamado classificador;
	private final Clock relogio;

	public AbrirChamado(ChamadoRepository repositorio, ClassificadorDeChamado classificador, Clock relogio) {
		this.repositorio = repositorio;
		this.classificador = classificador;
		this.relogio = relogio;
	}

	public Chamado executar(Comando comando) {
		Decisao decisao = decidir(comando);
		Chamado chamado = Chamado.abrir(comando.titulo(), comando.descricao(), decisao.categoria(),
				decisao.urgencia(), decisao.origem(), comando.solicitanteId(), relogio.instant());
		return repositorio.salvar(chamado);
	}

	private Decisao decidir(Comando comando) {
		if (comando.categoria() != null && comando.urgencia() != null) {
			return new Decisao(comando.categoria(), comando.urgencia(), OrigemClassificacao.INFORMADA);
		}
		try {
			Classificacao sugestao = classificador.classificar(comando.titulo(), comando.descricao());
			return new Decisao(preferir(comando.categoria(), sugestao.categoria()),
					preferir(comando.urgencia(), sugestao.urgencia()), OrigemClassificacao.IA);
		}
		catch (FalhaDaIaException ex) {
			// A IA nunca impede a abertura. O texto do usuário não vai para o log.
			LOG.warn("Classificação pela IA indisponível; o chamado aguardará classificação manual. {} ({})",
					ex.getMessage(), ex.getCause() == null ? "sem causa" : ex.getCause().getClass().getSimpleName());
			return new Decisao(preferir(comando.categoria(), CATEGORIA_PROVISORIA),
					preferir(comando.urgencia(), URGENCIA_PROVISORIA), OrigemClassificacao.AGUARDANDO_MANUAL);
		}
	}

	/** O que o cliente informou vale mais que qualquer sugestão. */
	private static <T> T preferir(T informado, T alternativa) {
		return informado != null ? informado : alternativa;
	}
}
