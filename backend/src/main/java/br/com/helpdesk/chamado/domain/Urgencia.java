package br.com.helpdesk.chamado.domain;

import java.time.Duration;
import java.time.Instant;

/** O prazo de atendimento é um dado de cada urgência, em horas corridas (sem calendário comercial). */
public enum Urgencia {

	CRITICA(Duration.ofHours(4)),
	ALTA(Duration.ofHours(8)),
	MEDIA(Duration.ofHours(24)),
	BAIXA(Duration.ofHours(72));

	private final Duration prazo;

	Urgencia(Duration prazo) {
		this.prazo = prazo;
	}

	public Duration prazo() {
		return prazo;
	}

	public Instant calcularPrazoAtendimento(Instant criadoEm) {
		return criadoEm.plus(prazo);
	}
}
