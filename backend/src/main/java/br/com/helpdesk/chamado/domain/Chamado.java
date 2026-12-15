package br.com.helpdesk.chamado.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "chamado")
public class Chamado {

	public static final int TITULO_TAMANHO_MAXIMO = 120;
	public static final int DESCRICAO_TAMANHO_MAXIMO = 4000;
	public static final int RESUMO_TAMANHO_MAXIMO = 2000;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = TITULO_TAMANHO_MAXIMO)
	private String titulo;

	@Column(nullable = false, length = DESCRICAO_TAMANHO_MAXIMO)
	private String descricao;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private CategoriaChamado categoria;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Urgencia urgencia;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private StatusChamado status;

	@Enumerated(EnumType.STRING)
	@Column(name = "origem_classificacao", nullable = false)
	private OrigemClassificacao origemClassificacao;

	@Column(name = "solicitante_id", nullable = false, updatable = false)
	private Long solicitanteId;

	@Column(name = "criado_em", nullable = false)
	private Instant criadoEm;

	@Column(name = "atualizado_em", nullable = false)
	private Instant atualizadoEm;

	@Column(name = "prazo_atendimento", nullable = false)
	private Instant prazoAtendimento;

	@Column(length = RESUMO_TAMANHO_MAXIMO)
	private String resumo;

	@Column(name = "resumido_em")
	private Instant resumidoEm;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "chamado_id", nullable = false)
	@OrderBy("id")
	private List<HistoricoStatus> historico = new ArrayList<>();

	protected Chamado() {
		// exigido pelo JPA
	}

	private Chamado(String titulo, String descricao, CategoriaChamado categoria, Urgencia urgencia,
			OrigemClassificacao origem, Long solicitanteId, Instant agora) {
		this.titulo = titulo;
		this.descricao = descricao;
		this.categoria = categoria;
		this.urgencia = urgencia;
		this.origemClassificacao = origem;
		this.solicitanteId = solicitanteId;
		this.status = StatusChamado.ABERTO;
		this.criadoEm = agora;
		this.atualizadoEm = agora;
		this.prazoAtendimento = urgencia.calcularPrazoAtendimento(agora);
	}

	/** O instante vem de fora para o domínio não depender do relógio do sistema (e ser testável). */
	public static Chamado abrir(String titulo, String descricao, CategoriaChamado categoria, Urgencia urgencia,
			Long solicitanteId, Instant agora) {
		return abrir(titulo, descricao, categoria, urgencia, OrigemClassificacao.INFORMADA, solicitanteId, agora);
	}

	/** Usado quando a classificação não vem de quem abriu: a origem diz de onde ela veio. */
	public static Chamado abrir(String titulo, String descricao, CategoriaChamado categoria, Urgencia urgencia,
			OrigemClassificacao origem, Long solicitanteId, Instant agora) {
		Objects.requireNonNull(origem, "origem da classificação é obrigatória");
		Objects.requireNonNull(categoria, "categoria é obrigatória");
		Objects.requireNonNull(urgencia, "urgência é obrigatória");
		Objects.requireNonNull(solicitanteId, "solicitante é obrigatório");
		Objects.requireNonNull(agora, "instante é obrigatório");
		return new Chamado(textoValido("título", titulo, TITULO_TAMANHO_MAXIMO),
				textoValido("descrição", descricao, DESCRICAO_TAMANHO_MAXIMO), categoria, urgencia, origem,
				solicitanteId, agora);
	}

	/**
	 * Define categoria e urgência depois da abertura. O prazo acompanha a urgência, mas continua
	 * contado a partir da abertura: reclassificar não dá mais tempo a ninguém por ter demorado.
	 */
	public void classificar(CategoriaChamado categoria, Urgencia urgencia, OrigemClassificacao origem,
			Instant agora) {
		Objects.requireNonNull(categoria, "categoria é obrigatória");
		Objects.requireNonNull(urgencia, "urgência é obrigatória");
		Objects.requireNonNull(origem, "origem da classificação é obrigatória");
		Objects.requireNonNull(agora, "instante é obrigatório");
		if (status == StatusChamado.FECHADO) {
			throw new ClassificacaoNaoPermitidaException(status);
		}
		this.categoria = categoria;
		this.urgencia = urgencia;
		this.origemClassificacao = origem;
		this.prazoAtendimento = urgencia.calcularPrazoAtendimento(criadoEm);
		this.atualizadoEm = agora;
	}

	public void registrarResumo(String texto, Instant agora) {
		this.resumo = textoValido("resumo", texto, RESUMO_TAMANHO_MAXIMO);
		this.resumidoEm = Objects.requireNonNull(agora, "instante é obrigatório");
	}

	/**
	 * Coloca o chamado em atendimento: o primeiro atendimento (ABERTO) ou a reabertura quando a
	 * solução não funcionou (RESOLVIDO). O histórico guarda o status anterior e distingue os dois casos.
	 */
	public void atender(Instant agora) {
		mudarPara(StatusChamado.EM_ATENDIMENTO, agora);
	}

	public void resolver(Instant agora) {
		mudarPara(StatusChamado.RESOLVIDO, agora);
	}

	public void fechar(Instant agora) {
		mudarPara(StatusChamado.FECHADO, agora);
	}

	private void mudarPara(StatusChamado destino, Instant agora) {
		Objects.requireNonNull(agora, "instante é obrigatório");
		if (!status.podeIrPara(destino)) {
			throw new TransicaoInvalidaException(status, destino);
		}
		historico.add(new HistoricoStatus(status, destino, agora));
		status = destino;
		atualizadoEm = agora;
	}

	private static String textoValido(String campo, String valor, int tamanhoMaximo) {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException(campo + " é obrigatório");
		}
		String limpo = valor.strip();
		if (limpo.length() > tamanhoMaximo) {
			throw new IllegalArgumentException(campo + " excede " + tamanhoMaximo + " caracteres");
		}
		return limpo;
	}

	public Long getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getDescricao() {
		return descricao;
	}

	public CategoriaChamado getCategoria() {
		return categoria;
	}

	public Urgencia getUrgencia() {
		return urgencia;
	}

	public OrigemClassificacao getOrigemClassificacao() {
		return origemClassificacao;
	}

	public String getResumo() {
		return resumo;
	}

	public Instant getResumidoEm() {
		return resumidoEm;
	}

	public Long getSolicitanteId() {
		return solicitanteId;
	}

	public StatusChamado getStatus() {
		return status;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public Instant getPrazoAtendimento() {
		return prazoAtendimento;
	}

	public List<HistoricoStatus> getHistorico() {
		return Collections.unmodifiableList(historico);
	}
}
