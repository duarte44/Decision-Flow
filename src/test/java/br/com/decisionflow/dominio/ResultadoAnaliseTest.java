package br.com.decisionflow.dominio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ResultadoAnaliseTest {

    // Criar uma solicitação válida para ser vinculada aos resultados dos testes
    private SolicitacaoCredito criarSolicitacao() {
        return new SolicitacaoCredito(
                new BigDecimal("3000"),
                new BigDecimal("6000"),
                5
        );
    }

    @Test
    void deveLancarExcecaoComStatusNulo() {
        // Garantir que o construtor rejeite um resultado sem status
        assertThrows(IllegalArgumentException.class, () ->
                new ResultadoAnalise(null, "teste de status null", criarSolicitacao()));
    }

    @Test
    void deveLancarExcecaoComJustificativaNula() {
        // Garantir que o construtor rejeite um resultado sem justificativa
        assertThrows(IllegalArgumentException.class, () ->
                new ResultadoAnalise(StatusDecisao.ANALISE_MANUAL, null, criarSolicitacao()));
    }

    @Test
    void deveLancarExcecaoComJustificativaEmBranco() {
        // Garantir que o construtor rejeite uma justificativa vazia
        assertThrows(IllegalArgumentException.class, () ->
                new ResultadoAnalise(StatusDecisao.ANALISE_MANUAL, "", criarSolicitacao()));
    }

    // Testar cada combinação inválida: justificativa nula e status nulo
    // (nullValues converte o texto "null" do CSV em null de verdade)
    @ParameterizedTest
    @CsvSource(
            value = {
                    "ANALISE_MANUAL, null",
                    "null, teste atualizar erro",
                    "ANALISE_MANUAL, ''",
                    "ANALISE_MANUAL, '   '"
            },
            nullValues = "null")
    void naoDeveAtualizarResultadoComDadosInvalidos(StatusDecisao statusDecisao, String justificativa) {
        // Usar o construtor vazio (do JPA) para testar apenas a validação da atualização
        ResultadoAnalise resultado = new ResultadoAnalise();

        assertThrows(IllegalArgumentException.class, () ->
                resultado.atualizarResultado(statusDecisao, justificativa));

    }


    @Test
    void deveAtualizarResultadoComDadosValidos() {
        // Criar um resultado inicial em análise manual

        ResultadoAnalise resultadoAnalise = new ResultadoAnalise(
                StatusDecisao.ANALISE_MANUAL,
                "teste de status null",
                criarSolicitacao());

        // Atualizar o resultado com dados válidos
        resultadoAnalise.atualizarResultado(StatusDecisao.APROVADA,
                "Teste para atualizarDados corretamente");

        // Verificar se o status e a justificativa foram substituídos
        assertEquals(StatusDecisao.APROVADA, resultadoAnalise.getStatus());
        assertEquals("Teste para atualizarDados corretamente", resultadoAnalise.getJustificativa());
    }

    @Test
    void deveCriarResultadoAnaliseComDadosValidos() {
        // Criar um resultado com dados válidos

        ResultadoAnalise resultadoAnalise = new ResultadoAnalise(
                StatusDecisao.ANALISE_MANUAL,
                "Teste para criar resultadoAnalise corretamente",
                criarSolicitacao());

        // Verificar se os dados do resultado foram preenchidos
        assertEquals(StatusDecisao.ANALISE_MANUAL, resultadoAnalise.getStatus());
        assertEquals("Teste para criar resultadoAnalise corretamente", resultadoAnalise.getJustificativa());

        // Verificar se a solicitação vinculada é a mesma informada na criação
        assertEquals(new BigDecimal("3000"), resultadoAnalise.getSolicitacaoCredito().getRendaMensal());
        assertEquals(new BigDecimal("6000"), resultadoAnalise.getSolicitacaoCredito().getValorSolicitado());
        assertEquals(5, resultadoAnalise.getSolicitacaoCredito().getPrazoMeses());
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                    "4500, null, null, 4500, 6000, 5",
                    "null, 9000, null, 3000, 9000, 5",
                    "null, null, 12,   3000, 6000, 12",
                    "4500, 9000, 12,   4500, 9000, 12",
                    "null, null, null, 3000, 6000, 5"
            },
            nullValues = "null"
    )
    void deveAtualizarDadosParcialmente(
            StatusDecisao statusDecisao,
            String justificativa,
            StatusDecisao statusDecisaoEsperado,
            String justificativaEsperada) {

        ResultadoAnalise resultadoAnalise = new ResultadoAnalise(
                StatusDecisao.ANALISE_MANUAL,
                "Teste para criar resultadoAnalise corretamente",
                criarSolicitacao());

        resultadoAnalise.atualizarResultado(
                statusDecisao, justificativa);

        assertEquals(statusDecisaoEsperado, resultadoAnalise.getStatus());
        assertEquals(justificativaEsperada, resultadoAnalise.getJustificativa());
    }

}
