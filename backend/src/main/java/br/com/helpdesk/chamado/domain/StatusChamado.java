package br.com.helpdesk.chamado.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cada status declara para onde pode ir. A regra fica aqui, e não em ifs dentro de Chamado,
 * para que um novo status mude um único lugar.
 */
public enum StatusChamado {

	ABERTO {
		@Override
		Set<StatusChamado> destinosPermitidos() {
			return EnumSet.of(EM_ATENDIMENTO);
		}
	},
	EM_ATENDIMENTO {
		@Override
		Set<StatusChamado> destinosPermitidos() {
			return EnumSet.of(RESOLVIDO);
		}
	},
	RESOLVIDO {
		// Volta para atendimento quando a solução não resolveu o problema.
		@Override
		Set<StatusChamado> destinosPermitidos() {
			return EnumSet.of(FECHADO, EM_ATENDIMENTO);
		}
	},
	FECHADO {
		@Override
		Set<StatusChamado> destinosPermitidos() {
			return EnumSet.noneOf(StatusChamado.class);
		}
	};

	abstract Set<StatusChamado> destinosPermitidos();

	public boolean podeIrPara(StatusChamado destino) {
		return destinosPermitidos().contains(destino);
	}
}
