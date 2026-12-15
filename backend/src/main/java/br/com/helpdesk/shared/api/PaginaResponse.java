package br.com.helpdesk.shared.api;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/** Formato próprio de página, para o contrato da API não depender da serialização do Spring Data. */
public record PaginaResponse<T>(List<T> conteudo, int pagina, int tamanho, long totalElementos, int totalPaginas) {

	public static <E, T> PaginaResponse<T> de(Page<E> pagina, Function<E, T> conversor) {
		return new PaginaResponse<>(pagina.getContent().stream().map(conversor).toList(), pagina.getNumber(),
				pagina.getSize(), pagina.getTotalElements(), pagina.getTotalPages());
	}
}
