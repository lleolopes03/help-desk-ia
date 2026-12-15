package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.application.AbrirChamado;
import br.com.helpdesk.chamado.application.CorrigirClassificacao;
import br.com.helpdesk.chamado.application.DetalharChamado;
import br.com.helpdesk.chamado.application.ListarChamados;
import br.com.helpdesk.chamado.application.MudarStatusChamado;
import br.com.helpdesk.chamado.application.ResumirChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.StatusChamado;
import br.com.helpdesk.shared.api.PaginaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
@ApiResponse(responseCode = "401", description = "Sem login")
public class ChamadoController {

	private static final String PAGINA_INICIAL = "0";
	private static final String TAMANHO_PADRAO = "20";

	private final AbrirChamado abrirChamado;
	private final ListarChamados listarChamados;
	private final DetalharChamado detalharChamado;
	private final MudarStatusChamado mudarStatusChamado;
	private final CorrigirClassificacao corrigirClassificacao;
	private final ResumirChamado resumirChamado;

	public ChamadoController(AbrirChamado abrirChamado, ListarChamados listarChamados,
			DetalharChamado detalharChamado, MudarStatusChamado mudarStatusChamado,
			CorrigirClassificacao corrigirClassificacao, ResumirChamado resumirChamado) {
		this.abrirChamado = abrirChamado;
		this.listarChamados = listarChamados;
		this.detalharChamado = detalharChamado;
		this.mudarStatusChamado = mudarStatusChamado;
		this.corrigirClassificacao = corrigirClassificacao;
		this.resumirChamado = resumirChamado;
	}

	@PostMapping
	@Operation(summary = "Abre um chamado",
			description = "O chamado nasce ABERTO, pertence a quem o abriu e o prazo sai da urgência. "
					+ "Sem categoria ou urgência, a IA classifica; se ela falhar, o chamado abre normalmente "
					+ "com origemClassificacao AGUARDANDO_MANUAL.")
	@ApiResponse(responseCode = "201", description = "Chamado criado")
	@ApiResponse(responseCode = "400", description = "Dados inválidos")
	public ResponseEntity<ChamadoResponse> abrir(@Valid @RequestBody AbrirChamadoRequest requisicao,
			@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
		Long solicitanteId = AcessoJwt.de(jwt).usuarioId();
		Chamado chamado = abrirChamado.executar(requisicao.paraComando(solicitanteId));
		URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(chamado.getId());
		return ResponseEntity.created(local).body(ChamadoResponse.de(chamado));
	}

	@GetMapping
	@Operation(summary = "Lista chamados",
			description = "Paginado, do mais recente para o mais antigo. CLIENTE vê só os próprios; "
					+ "ATENDENTE e ADMIN veem todos.")
	@ApiResponse(responseCode = "200", description = "Página de chamados")
	@ApiResponse(responseCode = "400", description = "Parâmetro inválido")
	public PaginaResponse<ChamadoResumoResponse> listar(
			@RequestParam(required = false) StatusChamado status,
			@RequestParam(name = "page", defaultValue = PAGINA_INICIAL) @Min(0) int pagina,
			@RequestParam(name = "size", defaultValue = TAMANHO_PADRAO) @Min(1)
					@Max(ListarChamados.TAMANHO_MAXIMO_PAGINA) int tamanho,
			@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
		return PaginaResponse.de(listarChamados.executar(AcessoJwt.de(jwt), status, pagina, tamanho),
				ChamadoResumoResponse::de);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Detalha um chamado", description = "Inclui o histórico de mudanças de status.")
	@ApiResponse(responseCode = "200", description = "Chamado encontrado")
	@ApiResponse(responseCode = "404", description = "Chamado não existe ou pertence a outro usuário")
	public ChamadoResponse detalhar(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
		return ChamadoResponse.de(detalharChamado.executar(AcessoJwt.de(jwt), id));
	}

	@PatchMapping("/{id}/status")
	@Operation(summary = "Muda o status de um chamado", description = "Somente ATENDENTE e ADMIN.")
	@ApiResponse(responseCode = "200", description = "Status alterado")
	@ApiResponse(responseCode = "403", description = "Sem permissão")
	@ApiResponse(responseCode = "404", description = "Chamado não existe")
	@ApiResponse(responseCode = "409", description = "Transição de status não permitida")
	public ChamadoResponse mudarStatus(@PathVariable Long id, @Valid @RequestBody MudarStatusRequest requisicao) {
		return ChamadoResponse.de(mudarStatusChamado.executar(id, requisicao.status()));
	}

	@PatchMapping("/{id}/classificacao")
	@Operation(summary = "Corrige categoria e urgência", description = "Somente ATENDENTE e ADMIN. Recalcula o prazo.")
	@ApiResponse(responseCode = "200", description = "Classificação corrigida")
	@ApiResponse(responseCode = "403", description = "Sem permissão")
	@ApiResponse(responseCode = "404", description = "Chamado não existe")
	@ApiResponse(responseCode = "409", description = "Chamado fechado não é reclassificado")
	public ChamadoResponse corrigirClassificacao(@PathVariable Long id,
			@Valid @RequestBody CorrigirClassificacaoRequest requisicao) {
		return ChamadoResponse.de(corrigirClassificacao.executar(id, requisicao.categoria(), requisicao.urgencia()));
	}

	@PostMapping("/{id}/resumo")
	@Operation(summary = "Gera o resumo do chamado e do histórico",
			description = "Somente ATENDENTE e ADMIN. Cada chamada consulta a IA e substitui o resumo anterior.")
	@ApiResponse(responseCode = "200", description = "Resumo gerado e gravado no chamado")
	@ApiResponse(responseCode = "403", description = "Sem permissão")
	@ApiResponse(responseCode = "404", description = "Chamado não existe")
	@ApiResponse(responseCode = "503", description = "IA indisponível ou com resposta inválida")
	public ChamadoResponse resumir(@PathVariable Long id) {
		return ChamadoResponse.de(resumirChamado.executar(id));
	}
}
