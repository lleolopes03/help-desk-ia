package br.com.helpdesk.chamado.domain;

import static br.com.helpdesk.chamado.domain.ChamadoTestes.ABERTURA;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.helpdesk.TestcontainersConfiguration;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

// Prova que o mapeamento JPA bate com a migration (ddl-auto=validate) e que o histórico persiste em cascata.
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ChamadoPersistenciaTests {

	@Autowired
	private EntityManager em;

	@Test
	void devePersistirEReleChamadoComHistorico() {
		Chamado chamado = ChamadoTestes.chamadoAberto(Urgencia.ALTA);
		Instant t1 = ABERTURA.plusSeconds(60);
		chamado.atender(t1);
		chamado.resolver(t1.plusSeconds(60));

		em.persist(chamado);
		em.flush();
		em.clear();

		Chamado lido = em.find(Chamado.class, chamado.getId());
		assertThat(lido.getTitulo()).isEqualTo("Impressora parada");
		assertThat(lido.getStatus()).isEqualTo(StatusChamado.RESOLVIDO);
		assertThat(lido.getUrgencia()).isEqualTo(Urgencia.ALTA);
		assertThat(lido.getPrazoAtendimento()).isEqualTo(ABERTURA.plus(Urgencia.ALTA.prazo()));
		assertThat(lido.getHistorico())
				.extracting(HistoricoStatus::getStatusNovo)
				.containsExactly(StatusChamado.EM_ATENDIMENTO, StatusChamado.RESOLVIDO);
	}
}
