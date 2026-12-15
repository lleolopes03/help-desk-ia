package br.com.helpdesk.usuario.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "usuario")
public class Usuario {

	public static final int NOME_TAMANHO_MAXIMO = 120;
	public static final int EMAIL_TAMANHO_MAXIMO = 254;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = NOME_TAMANHO_MAXIMO)
	private String nome;

	@Column(nullable = false, length = EMAIL_TAMANHO_MAXIMO, unique = true)
	private String email;

	@Column(name = "senha_hash", nullable = false)
	private String senhaHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Perfil perfil;

	@Column(name = "criado_em", nullable = false)
	private Instant criadoEm;

	protected Usuario() {
		// exigido pelo JPA
	}

	private Usuario(String nome, String email, String senhaHash, Perfil perfil, Instant criadoEm) {
		this.nome = nome;
		this.email = email;
		this.senhaHash = senhaHash;
		this.perfil = perfil;
		this.criadoEm = criadoEm;
	}

	/** Recebe o hash, nunca a senha: o domínio não sabe como a senha é protegida. */
	public static Usuario criar(String nome, String email, String senhaHash, Perfil perfil, Instant agora) {
		Objects.requireNonNull(perfil, "perfil é obrigatório");
		Objects.requireNonNull(agora, "instante é obrigatório");
		if (senhaHash == null || senhaHash.isBlank()) {
			throw new IllegalArgumentException("hash da senha é obrigatório");
		}
		return new Usuario(textoValido("nome", nome, NOME_TAMANHO_MAXIMO),
				normalizarEmail(email), senhaHash, perfil, agora);
	}

	/** Email não diferencia maiúsculas; guardar sempre em minúsculas evita duplicidade por caixa. */
	public static String normalizarEmail(String email) {
		return textoValido("email", email, EMAIL_TAMANHO_MAXIMO).toLowerCase(Locale.ROOT);
	}

	private static String textoValido(String campo, String valor, int tamanhoMaximo) {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException(campo + " é obrigatório");
		}
		String limpo = valor.strip();
		if (limpo.length() > tamanhoMaximo) {
			throw new IllegalArgumentException(campo + " excede " + tamanhoMaximo + " caracteres");
		}
		return limpo;
	}

	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getEmail() {
		return email;
	}

	public String getSenhaHash() {
		return senhaHash;
	}

	public Perfil getPerfil() {
		return perfil;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}
}
