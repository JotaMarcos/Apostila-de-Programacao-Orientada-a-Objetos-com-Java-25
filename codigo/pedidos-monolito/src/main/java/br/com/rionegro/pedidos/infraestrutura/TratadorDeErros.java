package br.com.rionegro.pedidos.infraestrutura;

import br.com.rionegro.pedidos.compartilhado.RecursoNaoEncontradoException;
import br.com.rionegro.pedidos.compartilhado.RegraDeNegocioException;
import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Respostas de erro padronizadas segundo a RFC 9457 (Problem Details for HTTP APIs). */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final String BASE = "https://api.rionegro.com.br/problemas/";

    @ExceptionHandler(RegraDeNegocioException.class)
    ProblemDetail regraDeNegocio(RegraDeNegocioException ex) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
        pd.setType(URI.create(BASE + ex.codigo().toLowerCase().replace('_', '-')));
        pd.setTitle("Regra de negócio violada");
        pd.setProperty("codigo", ex.codigo());
        return pd;
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail naoEncontrado(RecursoNaoEncontradoException ex) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setType(URI.create(BASE + "recurso-nao-encontrado"));
        pd.setTitle("Recurso não encontrado");
        return pd;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail conflito(ObjectOptimisticLockingFailureException ex) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "O recurso foi alterado por outra requisição; repita a operação");
        pd.setType(URI.create(BASE + "conflito-de-concorrencia"));
        pd.setTitle("Conflito de concorrência");
        return pd;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dados de entrada inválidos");
        pd.setType(URI.create(BASE + "dados-invalidos"));
        pd.setTitle("Requisição inválida");
        Map<String, String> erros = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(f -> f.getField(),
                        f -> String.valueOf(f.getDefaultMessage()), (a, b) -> a));
        pd.setProperty("erros", erros);
        return ResponseEntity.badRequest().body(pd);
    }
}
