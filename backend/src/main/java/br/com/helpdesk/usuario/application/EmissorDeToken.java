package br.com.helpdesk.usuario.application;

import br.com.helpdesk.usuario.domain.Usuario;

/** Porta: o caso de uso pede um token e não sabe que ele é um JWT. */
public interface EmissorDeToken {

	TokenAcesso emitir(Usuario usuario);
}
