package br.com.helpdesk.usuario.api;

import br.com.helpdesk.usuario.application.Autenticar;
import br.com.helpdesk.usuario.application.CadastrarUsuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação")
@SecurityRequirements
public class AuthController {

	private final CadastrarUsuario cadastrarUsuario;
	private final Autenticar autenticar;

	public AuthController(CadastrarUsuario cadastrarUsuario, Autenticar autenticar) {
		this.cadastrarUsuario = cadastrarUsuario;
		this.autenticar = autenticar;
	}

	@PostMapping("/cadastro")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Cadastra um cliente", description = "Todo cadastro público entra com o perfil CLIENTE.")
	@ApiResponse(responseCode = "201", description = "Usuário criado")
	@ApiResponse(responseCode = "400", description = "Dados inválidos")
	@ApiResponse(responseCode = "409", description = "Email já cadastrado")
	public UsuarioResponse cadastrar(@Valid @RequestBody CadastroRequest requisicao) {
		return UsuarioResponse.de(cadastrarUsuario.executar(requisicao.paraComando()));
	}

	@PostMapping("/login")
	@Operation(summary = "Autentica e devolve o token JWT",
			description = "Use o token no botão Authorize do Swagger ou no header Authorization: Bearer.")
	@ApiResponse(responseCode = "200", description = "Token emitido")
	@ApiResponse(responseCode = "401", description = "Email ou senha inválidos")
	public TokenResponse login(@Valid @RequestBody LoginRequest requisicao) {
		return TokenResponse.de(autenticar.executar(requisicao.email(), requisicao.senha()));
	}
}
