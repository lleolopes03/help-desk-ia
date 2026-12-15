package br.com.helpdesk.chamado.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Registro imutável de uma mudança de status. Só o Chamado cria instâncias. */
@Entity
@Table(name = "historico_status")
public class HistoricoStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(name = "status_anterior", nullable = false)
	private StatusChamado statusAnterior;

	@Enumerated(EnumType.STRING)
	@Column(name = "status_novo", nullable = false)
	private StatusChamado statusNovo;

	@Column(name = "alterado_em", nullable = false)
	private Instant alteradoEm;

	protected HistoricoStatus() {
		// exigido pelo JPA
	}

	HistoricoStatus(StatusChamado statusAnterior, StatusChamado statusNovo, Instant alteradoEm) {
		this.statusAnterior = statusAnterior;
		this.statusNovo = statusNovo;
		this.alteradoEm = alteradoEm;
	}

	public StatusChamado getStatusAnterior() {
		return statusAnterior;
	}

	public StatusChamado getStatusNovo() {
		return statusNovo;
	}

	public Instant getAlteradoEm() {
		return alteradoEm;
	}
}
