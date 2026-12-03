package br.com.decisionflow.exception;

public class SolicitacaoNaoEncontradaException extends RuntimeException{

    public SolicitacaoNaoEncontradaException(String solicitaçãoNãoEncontrada) {
        super(solicitaçãoNãoEncontrada);
    }
}
