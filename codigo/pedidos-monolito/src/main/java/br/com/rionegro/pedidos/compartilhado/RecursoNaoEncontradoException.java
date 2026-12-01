package br.com.rionegro.pedidos.compartilhado;

/** Recurso inexistente; traduzido para HTTP 404 pela camada web. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Object identificador) {
        super("%s '%s' não encontrado".formatted(recurso, identificador));
    }
}
