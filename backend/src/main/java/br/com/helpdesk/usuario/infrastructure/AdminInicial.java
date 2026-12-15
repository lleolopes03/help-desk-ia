package br.com.helpdesk.usuario.infrastructure;

import br.com.helpdesk.usuario.application.CadastrarUsuario;
import br.com.helpdesk.usuario.application.UsuarioRepository;
import br.com.helpdesk.usuario.domain.Perfil;
import br.com.helpdesk.usuario.domain.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Cria o primeiro ADMIN a partir de variáveis de ambiente, já que não há como cadastrá-lo pela API.
 * Sem as variáveis, não faz nada: nenhuma credencial existe no código.
 */
@Component
class AdminInicial implements ApplicationRunner {

	private static final Logger LOG = LoggerFactory.getLogger(AdminInicial.class);
	private static final String NOME_DO_ADMIN = "Administrador";

	private final CadastrarUsuario cadastrarUsuario;
	private final UsuarioRepository repositorio;
	private final String email;
	private final String senha;

	AdminInicial(CadastrarUsuario cadastrarUsuario, UsuarioRepository repositorio,
			@Value("${app.admin.email:}") String email, @Value("${app.admin.senha:}") String senha) {
		this.cadastrarUsuario = cadastrarUsuario;
		this.repositorio = repositorio;
		this.email = email;
		this.senha = senha;
	}

	@Override
	public void run(ApplicationArguments argumentos) {
		if (email.isBlank() || senha.isBlank()) {
			return;
		}
		if (repositorio.existePorEmail(Usuario.normalizarEmail(email))) {
			return;
		}
		cadastrarUsuario.executar(new CadastrarUsuario.Comando(NOME_DO_ADMIN, email, senha, Perfil.ADMIN));
		LOG.info("Administrador inicial criado.");
	}
}
