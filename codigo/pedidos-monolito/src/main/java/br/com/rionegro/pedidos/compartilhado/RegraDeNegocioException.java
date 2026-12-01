package br.com.rionegro.pedidos.compartilhado;

/** Violação de uma regra de negócio; traduzida para HTTP 422 pela camada web. */
public class RegraDeNegocioException extends RuntimeException {

    private final String codigo;

    public RegraDeNegocioException(String codigo, String mensagem) {
        super(mensagem);
        this.codigo = codigo;
    }

    public String codigo() {
        return codigo;
    }
}
