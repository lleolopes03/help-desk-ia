package br.com.helpdesk.chamado.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbrirChamadoTest {

	private static final Instant AGORA = Instant.parse("2026-02-01T10:00:00Z");

	@Mock
	private ChamadoRepository repositorio;

	@Test
	void deveSalvarChamadoAbertoComPrazoDaUrgencia() {
		when(repositorio.salvar(any(Chamado.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
		AbrirChamado abrirChamado = new AbrirChamado(repositorio, Clock.fixed(AGORA, ZoneOffset.UTC));

		Chamado resultado = abrirChamado.executar(
				new AbrirChamado.Comando("Sem rede", "Sala 3", CategoriaChamado.INCIDENTE, Urgencia.ALTA, 5L));

		ArgumentCaptor<Chamado> salvo = ArgumentCaptor.forClass(Chamado.class);
		verify(repositorio).salvar(salvo.capture());
		assertThat(salvo.getValue()).isSameAs(resultado);
		assertThat(resultado.getStatus()).isEqualTo(StatusChamado.ABERTO);
		assertThat(resultado.getSolicitanteId()).isEqualTo(5L);
		assertThat(resultado.getCriadoEm()).isEqualTo(AGORA);
		assertThat(resultado.getPrazoAtendimento()).isEqualTo(AGORA.plus(Urgencia.ALTA.prazo()));
	}
}
