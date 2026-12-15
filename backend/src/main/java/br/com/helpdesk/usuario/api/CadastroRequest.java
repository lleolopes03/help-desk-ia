package br.com.helpdesk.usuario.api;

import br.com.helpdesk.usuario.application.CadastrarUsuario;
import br.com.helpdesk.usuario.domain.Perfil;
import br.com.helpdesk.usuario.domain.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cadastro público: não tem campo de perfil, então todo mundo entra como CLIENTE. */
public record CadastroRequest(
		@NotBlank @Size(max = Usuario.NOME_TAMANHO_MAXIMO) String nome,
		@Schema(example = "maria@empresa.com") @NotBlank @Email @Size(max = Usuario.EMAIL_TAMANHO_MAXIMO) String email,
		@Schema(description = "De 8 a 72 caracteres") @NotBlank
		@Size(min = CadastrarUsuario.SENHA_TAMANHO_MINIMO, max = CadastrarUsuario.SENHA_BYTES_MAXIMO) String senha) {

	CadastrarUsuario.Comando paraComando() {
		return new CadastrarUsuario.Comando(nome, email, senha, Perfil.CLIENTE);
	}
}
