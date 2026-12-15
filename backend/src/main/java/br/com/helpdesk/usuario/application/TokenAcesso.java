package br.com.helpdesk.usuario.application;

import java.time.Instant;

public record TokenAcesso(String valor, Instant expiraEm) {
}
