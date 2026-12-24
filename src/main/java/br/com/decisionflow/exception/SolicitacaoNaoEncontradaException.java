package br.com.decisionflow.exception;

// Indica que a solicitação ou o seu resultado não existe; o GlobalExceptionHandler a converte em HTTP 404.
public class SolicitacaoNaoEncontradaException extends RuntimeException{

    public SolicitacaoNaoEncontradaException(String solicitaçãoNãoEncontrada) {
        super(solicitaçãoNãoEncontrada);
    }
}
