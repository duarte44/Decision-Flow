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
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao();

        // Act & Assert
        // Garantir que o construtor rejeite um resultado sem status
        assertThrows(IllegalArgumentException.class, () ->
                new ResultadoAnalise(null, "teste de status null", solicitacao));
    }

    @Test
    void deveLancarExcecaoComJustificativaNula() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao();

        // Act & Assert
        // Garantir que o construtor rejeite um resultado sem justificativa
        assertThrows(IllegalArgumentException.class, () ->
                new ResultadoAnalise(StatusDecisao.ANALISE_MANUAL, null, solicitacao));
    }

    @Test
    void deveLancarExcecaoComJustificativaEmBranco() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao();

        // Act & Assert
        // Garantir que o construtor rejeite uma justificativa vazia
        assertThrows(IllegalArgumentException.class, () ->
                new ResultadoAnalise(StatusDecisao.ANALISE_MANUAL, "", solicitacao));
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
        // Arrange
        // Usar o construtor vazio (do JPA) para testar apenas a validação da atualização
        ResultadoAnalise resultado = new ResultadoAnalise();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                resultado.atualizarResultado(statusDecisao, justificativa));

    }


    @Test
    void deveAtualizarResultadoComDadosValidos() {
        // Arrange
        // Criar um resultado inicial em análise manual
        ResultadoAnalise resultadoAnalise = new ResultadoAnalise(
                StatusDecisao.ANALISE_MANUAL,
                "teste de status null",
                criarSolicitacao());

        // Act
        resultadoAnalise.atualizarResultado(StatusDecisao.APROVADA,
                "Teste para atualizarDados corretamente");

        // Assert
        // Verificar se o status e a justificativa foram substituídos
        assertEquals(StatusDecisao.APROVADA, resultadoAnalise.getStatus());
        assertEquals("Teste para atualizarDados corretamente", resultadoAnalise.getJustificativa());
    }

    @Test
    void deveCriarResultadoAnaliseComDadosValidos() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao();

        // Act
        ResultadoAnalise resultadoAnalise = new ResultadoAnalise(
                StatusDecisao.ANALISE_MANUAL,
                "Teste para criar resultadoAnalise corretamente",
                solicitacao);

        // Assert
        // Verificar se os dados do resultado foram preenchidos
        assertEquals(StatusDecisao.ANALISE_MANUAL, resultadoAnalise.getStatus());
        assertEquals("Teste para criar resultadoAnalise corretamente", resultadoAnalise.getJustificativa());

        // Verificar se a solicitação vinculada é a mesma informada na criação
        assertEquals(new BigDecimal("3000"), resultadoAnalise.getSolicitacaoCredito().getRendaMensal());
        assertEquals(new BigDecimal("6000"), resultadoAnalise.getSolicitacaoCredito().getValorSolicitado());
        assertEquals(5, resultadoAnalise.getSolicitacaoCredito().getPrazoMeses());
    }


}
