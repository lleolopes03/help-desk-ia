package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.application.AbrirChamado;
import br.com.helpdesk.chamado.application.DetalharChamado;
import br.com.helpdesk.chamado.application.ListarChamados;
import br.com.helpdesk.chamado.application.MudarStatusChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import br.com.helpdesk.shared.api.PaginaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/chamados")
@Tag(name = "Chamados")
public class ChamadoController {

	private static final String PAGINA_INICIAL = "0";
	private static final String TAMANHO_PADRAO = "20";

	private final AbrirChamado abrirChamado;
	private final ListarChamados listarChamados;
	private final DetalharChamado detalharChamado;
	private final MudarStatusChamado mudarStatusChamado;

	public ChamadoController(AbrirChamado abrirChamado, ListarChamados listarChamados,
			DetalharChamado detalharChamado, MudarStatusChamado mudarStatusChamado) {
		this.abrirChamado = abrirChamado;
		this.listarChamados = listarChamados;
		this.detalharChamado = detalharChamado;
		this.mudarStatusChamado = mudarStatusChamado;
	}

	@PostMapping
	@Operation(summary = "Abre um chamado", description = "O chamado nasce ABERTO e o prazo sai da urgência.")
	@ApiResponse(responseCode = "201", description = "Chamado criado")
	@ApiResponse(responseCode = "400", description = "Dados inválidos")
	public ResponseEntity<ChamadoResponse> abrir(@Valid @RequestBody AbrirChamadoRequest requisicao) {
		Chamado chamado = abrirChamado.executar(requisicao.paraComando());
		URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(chamado.getId());
		return ResponseEntity.created(local).body(ChamadoResponse.de(chamado));
	}

	@GetMapping
	@Operation(summary = "Lista chamados", description = "Paginado, do mais recente para o mais antigo.")
	@ApiResponse(responseCode = "200", description = "Página de chamados")
	@ApiResponse(responseCode = "400", description = "Parâmetro inválido")
	public PaginaResponse<ChamadoResumoResponse> listar(
			@RequestParam(required = false) StatusChamado status,
			@RequestParam(name = "page", defaultValue = PAGINA_INICIAL) @Min(0) int pagina,
			@RequestParam(name = "size", defaultValue = TAMANHO_PADRAO) @Min(1)
					@Max(ListarChamados.TAMANHO_MAXIMO_PAGINA) int tamanho) {
		return PaginaResponse.de(listarChamados.executar(status, pagina, tamanho), ChamadoResumoResponse::de);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Detalha um chamado", description = "Inclui o histórico de mudanças de status.")
	@ApiResponse(responseCode = "200", description = "Chamado encontrado")
	@ApiResponse(responseCode = "404", description = "Chamado não existe")
	public ChamadoResponse detalhar(@PathVariable Long id) {
		return ChamadoResponse.de(detalharChamado.executar(id));
	}

	@PatchMapping("/{id}/status")
	@Operation(summary = "Muda o status de um chamado")
	@ApiResponse(responseCode = "200", description = "Status alterado")
	@ApiResponse(responseCode = "404", description = "Chamado não existe")
	@ApiResponse(responseCode = "409", description = "Transição de status não permitida")
	public ChamadoResponse mudarStatus(@PathVariable Long id, @Valid @RequestBody MudarStatusRequest requisicao) {
		return ChamadoResponse.de(mudarStatusChamado.executar(id, requisicao.status()));
	}
}
