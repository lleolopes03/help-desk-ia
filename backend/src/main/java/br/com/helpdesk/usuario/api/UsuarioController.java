package br.com.helpdesk.usuario.api;

import br.com.helpdesk.usuario.application.CadastrarUsuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários")
public class UsuarioController {

	private final CadastrarUsuario cadastrarUsuario;

	public UsuarioController(CadastrarUsuario cadastrarUsuario) {
		this.cadastrarUsuario = cadastrarUsuario;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Cria um usuário com o perfil escolhido", description = "Somente ADMIN.")
	@ApiResponse(responseCode = "201", description = "Usuário criado")
	@ApiResponse(responseCode = "401", description = "Sem login")
	@ApiResponse(responseCode = "403", description = "Sem permissão")
	@ApiResponse(responseCode = "409", description = "Email já cadastrado")
	public UsuarioResponse criar(@Valid @RequestBody CriarUsuarioRequest requisicao) {
		return UsuarioResponse.de(cadastrarUsuario.executar(requisicao.paraComando()));
	}
}
