package br.com.helpdesk.shared.api;

import br.com.helpdesk.chamado.application.ChamadoNaoEncontradoException;
import br.com.helpdesk.chamado.domain.ClassificacaoNaoPermitidaException;
import br.com.helpdesk.chamado.domain.TransicaoInvalidaException;
import br.com.helpdesk.ia.application.FalhaDaIaException;
import br.com.helpdesk.usuario.application.CredenciaisInvalidasException;
import br.com.helpdesk.usuario.application.EmailJaCadastradoException;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Único ponto que traduz exceções em HTTP. Herda os erros do próprio Spring MVC (JSON inválido,
 * parâmetro com tipo errado etc.), que já saem como ProblemDetail.
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail problema = ex.getBody();
		problema.setTitle("Dados inválidos");
		problema.setDetail("Um ou mais campos são inválidos.");
		problema.setProperty("erros", ex.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.toMap(FieldError::getField, erro -> String.valueOf(erro.getDefaultMessage()),
						(primeiro, segundo) -> primeiro)));
		return handleExceptionInternal(ex, problema, headers, status, request);
	}

	@ExceptionHandler(ChamadoNaoEncontradoException.class)
	ProblemDetail chamadoNaoEncontrado(ChamadoNaoEncontradoException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problema.setTitle("Chamado não encontrado");
		return problema;
	}

	@ExceptionHandler(EmailJaCadastradoException.class)
	ProblemDetail emailJaCadastrado(EmailJaCadastradoException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problema.setTitle("Email já cadastrado");
		return problema;
	}

	@ExceptionHandler(CredenciaisInvalidasException.class)
	ResponseEntity<ProblemDetail> credenciaisInvalidas(CredenciaisInvalidasException ex) {
		return naoAutenticado("Credenciais inválidas", ex.getMessage());
	}

	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<ProblemDetail> naoAutenticado(AuthenticationException ex) {
		return naoAutenticado("Não autenticado", "Informe um token válido no header Authorization.");
	}

	@ExceptionHandler(AccessDeniedException.class)
	ProblemDetail semPermissao(AccessDeniedException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
				"Você não tem permissão para esta operação.");
		problema.setTitle("Acesso negado");
		return problema;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ProblemDetail argumentoInvalido(IllegalArgumentException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problema.setTitle("Dados inválidos");
		return problema;
	}

	@ExceptionHandler(TransicaoInvalidaException.class)
	ProblemDetail transicaoInvalida(TransicaoInvalidaException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problema.setTitle("Transição de status inválida");
		return problema;
	}

	@ExceptionHandler(ClassificacaoNaoPermitidaException.class)
	ProblemDetail classificacaoNaoPermitida(ClassificacaoNaoPermitidaException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problema.setTitle("Classificação não permitida");
		return problema;
	}

	/** A causa técnica vai só para o log; o cliente precisa saber apenas que pode tentar de novo. */
	@ExceptionHandler(FalhaDaIaException.class)
	ProblemDetail iaIndisponivel(FalhaDaIaException ex) {
		LOG.warn("IA indisponível: {}", ex.getMessage(), ex);
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
				"O serviço de IA não está disponível agora. Tente novamente em instantes.");
		problema.setTitle("IA indisponível");
		return problema;
	}

	private ResponseEntity<ProblemDetail> naoAutenticado(String titulo, String detalhe) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, detalhe);
		problema.setTitle(titulo);
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
				.body(problema);
	}

	/** O detalhe real vai só para o log: a resposta não pode expor internals ao cliente. */
	@ExceptionHandler(Exception.class)
	ProblemDetail erroInesperado(Exception ex) {
		LOG.error("Erro inesperado", ex);
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
				"Erro interno. Tente novamente mais tarde.");
		problema.setTitle("Erro interno");
		return problema;
	}
}
