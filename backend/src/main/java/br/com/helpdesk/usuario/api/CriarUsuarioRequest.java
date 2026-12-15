package br.com.helpdesk.usuario.api;

import br.com.helpdesk.usuario.application.CadastrarUsuario;
import br.com.helpdesk.usuario.domain.Perfil;
import br.com.helpdesk.usuario.domain.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Uso exclusivo do ADMIN: aqui o perfil é escolhido. */
public record CriarUsuarioRequest(
		@NotBlank @Size(max = Usuario.NOME_TAMANHO_MAXIMO) String nome,
		@NotBlank @Email @Size(max = Usuario.EMAIL_TAMANHO_MAXIMO) String email,
		@NotBlank @Size(min = CadastrarUsuario.SENHA_TAMANHO_MINIMO, max = CadastrarUsuario.SENHA_BYTES_MAXIMO)
		String senha,
		@NotNull Perfil perfil) {

	CadastrarUsuario.Comando paraComando() {
		return new CadastrarUsuario.Comando(nome, email, senha, perfil);
	}
}
