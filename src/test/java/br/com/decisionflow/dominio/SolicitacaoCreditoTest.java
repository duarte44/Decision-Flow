package br.com.decisionflow.dominio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SolicitacaoCreditoTest {

    private SolicitacaoCredito criarSolicitacao() {
        return new SolicitacaoCredito(
                new BigDecimal("3000"),
                new BigDecimal("6000"),
                5
        );
    }

    @Test
    void deveCriarSolicitacaoComDadosValidos() {
        SolicitacaoCredito solicitacao = new SolicitacaoCredito(
                new BigDecimal("3000"),
                new BigDecimal("6000"),
                5
        );

        assertEquals(new BigDecimal("3000"), solicitacao.getRendaMensal());
        assertEquals(new BigDecimal("6000"), solicitacao.getValorSolicitado());
        assertEquals(5, solicitacao.getPrazoMeses());
    }

    @Test
    void naoDeveCriarSolicitacaoComDadosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new SolicitacaoCredito(
                new BigDecimal("3000"),
                BigDecimal.ZERO,
                5
        ));

    }

    @Test
    void naoDevePermitirPrazoZero() {
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(new BigDecimal("3000"), new BigDecimal("6000"), 0));
    }

    @Test
    void naoDevePermitirValorSolicitadoZero() {
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(new BigDecimal("3000"), BigDecimal.ZERO, 5));
    }

    @Test
    void naoDevePermitirRendaZero() {
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(BigDecimal.ZERO, new BigDecimal("3000"), 5));
    }

    @Test
    void naoDevePermitirRendaNula() {
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(
                        null,
                        new BigDecimal("3000"), 5));
    }

    @Test
    void naoDevePermitirValorSolicitadoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(
                        new BigDecimal("3000"),
                        null, 5));
    }

    @Test
    void naoDevePermitirValorNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(
                        new BigDecimal("-3000"),
                        new BigDecimal("6000"), 5));
    }


    @ParameterizedTest
    @CsvSource(
            value = {
                    "3000, 0, 12",
                    "0, 3000, 12",
                    "3000, 3000, 0",
                    "3000, 3000, null",
                    "3000, null, 12",
                    "null, 3000, 12",
                    "-3000, 3000, 12",
                    "3000, -3000, 12",
                    "3000, 3000, -12"
            },
            nullValues = "null"
    )
    void naoDeveAtualizarDados(
            BigDecimal rendaMensal,
            BigDecimal valorSolicitado,
            Integer prazoMeses) {

        SolicitacaoCredito solicitacao = criarSolicitacao();

        assertThrows(IllegalArgumentException.class,
                () -> solicitacao.atualizarDados(
                        rendaMensal,
                        valorSolicitado,
                        prazoMeses
                ));
    }

    @Test
    void deveAtualizarDadosValidos() {
        SolicitacaoCredito solicitacao = new SolicitacaoCredito(
                new BigDecimal("3000"),
                new BigDecimal("6000"),
                5
        );
        solicitacao.atualizarDados(new BigDecimal("12000"),
                new BigDecimal("9000"),
                7);

        assertEquals(new BigDecimal("12000"), solicitacao.getRendaMensal());
        assertEquals(new BigDecimal("9000"), solicitacao.getValorSolicitado());
        assertEquals(7, solicitacao.getPrazoMeses());
    }



}