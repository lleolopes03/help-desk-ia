package br.com.helpdesk.usuario.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HashDeSenhaBCryptTest {

	private final HashDeSenhaBCrypt hash = new HashDeSenhaBCrypt();

	@Test
	void deveGerarHashBCryptDiferenteDaSenha() {
		String resultado = hash.gerar("senha-segura");

		assertThat(resultado).isNotEqualTo("senha-segura").startsWith("$2");
	}

	@Test
	void deveGerarHashesDiferentesParaAMesmaSenhaPorCausaDoSal() {
		assertThat(hash.gerar("senha-segura")).isNotEqualTo(hash.gerar("senha-segura"));
	}

	@Test
	void deveConferirSenhaCertaERecusarErradaOuNula() {
		String resultado = hash.gerar("senha-segura");

		assertThat(hash.confere("senha-segura", resultado)).isTrue();
		assertThat(hash.confere("outra-senha", resultado)).isFalse();
		assertThat(hash.confere(null, resultado)).isFalse();
	}
}
