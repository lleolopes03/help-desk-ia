package br.com.helpdesk.usuario.infrastructure;

import br.com.helpdesk.usuario.application.HashDeSenha;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class HashDeSenhaBCrypt implements HashDeSenha {

	private final PasswordEncoder codificador = new BCryptPasswordEncoder();

	@Override
	public String gerar(String senha) {
		return codificador.encode(senha);
	}

	@Override
	public boolean confere(String senha, String hash) {
		return senha != null && codificador.matches(senha, hash);
	}
}
