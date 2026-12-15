package br.com.helpdesk.chamado.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ListarChamadosTest {

	private static final PageRequest PAGINA_ESPERADA = PageRequest.of(2, 10, Sort.by(Sort.Direction.DESC, "criadoEm"));

	@Mock
	private ChamadoRepository repositorio;

	@InjectMocks
	private ListarChamados listarChamados;

	@Test
	void deveRepassarFiltroEPaginacaoOrdenandoPelosMaisRecentes() {
		Page<Chamado> pagina = new PageImpl<>(List.of());
		when(repositorio.listar(StatusChamado.ABERTO, PAGINA_ESPERADA)).thenReturn(pagina);

		Page<Chamado> resultado = listarChamados.executar(StatusChamado.ABERTO, 2, 10);

		assertThat(resultado).isSameAs(pagina);
	}

	@Test
	void deveListarTodosQuandoNaoHaFiltroDeStatus() {
		Page<Chamado> pagina = new PageImpl<>(List.of());
		when(repositorio.listar(null, PAGINA_ESPERADA)).thenReturn(pagina);

		listarChamados.executar(null, 2, 10);

		verify(repositorio).listar(null, PAGINA_ESPERADA);
	}
}
