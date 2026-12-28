package br.com.decisionflow.dominio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SolicitacaoCreditoTest {

    // Criar uma solicitação válida para reaproveitar nos testes
    private SolicitacaoCredito criarSolicitacao() {
        return new SolicitacaoCredito(
                new BigDecimal("3000"),
                new BigDecimal("6000"),
                5
        );
    }

    @Test
    void deveCriarSolicitacaoComDadosValidos() {
        // Arrange
        BigDecimal rendaMensal = new BigDecimal("3000");
        BigDecimal valorSolicitado = new BigDecimal("6000");
        Integer prazoMeses = 5;

        // Act
        SolicitacaoCredito solicitacao = new SolicitacaoCredito(rendaMensal, valorSolicitado, prazoMeses);

        // Assert
        // Verificar se os dados informados foram preenchidos
        assertEquals(new BigDecimal("3000"), solicitacao.getRendaMensal());
        assertEquals(new BigDecimal("6000"), solicitacao.getValorSolicitado());
        assertEquals(5, solicitacao.getPrazoMeses());
    }

    @Test
    void naoDeveCriarSolicitacaoComDadosInvalidos() {
        // Act & Assert
        // Garantir que o construtor rejeite dados inválidos (valor solicitado zerado)
        assertThrows(IllegalArgumentException.class, () -> new SolicitacaoCredito(
                new BigDecimal("3000"),
                BigDecimal.ZERO,
                5
        ));

    }

    @Test
    void naoDevePermitirPrazoZero() {
        // Act & Assert
        // Garantir que o construtor rejeite prazo zero
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(new BigDecimal("3000"), new BigDecimal("6000"), 0));
    }

    @Test
    void naoDevePermitirRendaZero() {
        // Act & Assert
        // Garantir que o construtor rejeite renda zero
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(BigDecimal.ZERO, new BigDecimal("3000"), 5));
    }

    @Test
    void naoDevePermitirRendaNula() {
        // Act & Assert
        // Garantir que o construtor rejeite renda nula
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(
                        null,
                        new BigDecimal("3000"), 5));
    }

    @Test
    void naoDevePermitirValorSolicitadoNulo() {
        // Act & Assert
        // Garantir que o construtor rejeite valor solicitado nulo
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(
                        new BigDecimal("3000"),
                        null, 5));
    }

    @Test
    void naoDevePermitirRendaNegativa() {
        // Act & Assert
        // Garantir que o construtor rejeite valores negativos (renda negativa)
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(
                        new BigDecimal("-3000"),
                        new BigDecimal("6000"), 5));
    }


    // Testar cada campo inválido na atualização: valor zero, nulo ou negativo
    // Cada linha: renda, valor solicitado, prazo (nullValues converte o texto "null" em null)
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

        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao();

        // Act & Assert
        // Rejeitar os dados inválidos tanto na criação quanto na atualização
        assertThrows(IllegalArgumentException.class,
                () -> new SolicitacaoCredito(
                        rendaMensal,
                        valorSolicitado,
                        prazoMeses
                ));

        assertThrows(IllegalArgumentException.class,
                () -> solicitacao.atualizarDados(
                        rendaMensal,
                        valorSolicitado,
                        prazoMeses
                ));
    }

    @Test
    void deveAtualizarDadosValidos() {
        // Arrange
        SolicitacaoCredito solicitacao = new SolicitacaoCredito(
                new BigDecimal("3000"),
                new BigDecimal("6000"),
                5
        );

        // Act
        solicitacao.atualizarDados(new BigDecimal("12000"),
                new BigDecimal("9000"),
                7);

        // Assert
        // Verificar se os novos dados substituíram os anteriores
        assertEquals(new BigDecimal("12000"), solicitacao.getRendaMensal());
        assertEquals(new BigDecimal("9000"), solicitacao.getValorSolicitado());
        assertEquals(7, solicitacao.getPrazoMeses());
    }


    @Test
    void naoDeveAtualizarDadosParcialmenteComRendaNegativa() {
        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao();

        // Act & Assert
        // Rejeitar a renda negativa mesmo quando os demais campos forem omitidos
        assertThrows(IllegalArgumentException.class,
                () -> solicitacao.atualizarDadosParcialmente(new BigDecimal("-3000"), null, null));

        // Preservar os dados originais após a tentativa inválida
        assertEquals(new BigDecimal("3000"), solicitacao.getRendaMensal());
        assertEquals(new BigDecimal("6000"), solicitacao.getValorSolicitado());
        assertEquals(5, solicitacao.getPrazoMeses());
    }

    // Alterar apenas os campos informados; os nulos mantêm os valores atuais
    // Cada linha: renda, valor e prazo recebidos, seguidos de renda, valor e prazo esperados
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
            BigDecimal rendaMensal,
            BigDecimal valorSolicitado,
            Integer prazoMeses,
            BigDecimal rendaEsperada,
            BigDecimal valorEsperado,
            Integer prazoEsperado) {

        // Arrange
        SolicitacaoCredito solicitacao = criarSolicitacao();

        // Act
        solicitacao.atualizarDadosParcialmente(
                rendaMensal, valorSolicitado, prazoMeses);

        // Assert
        assertEquals(rendaEsperada, solicitacao.getRendaMensal());
        assertEquals(valorEsperado, solicitacao.getValorSolicitado());
        assertEquals(prazoEsperado, solicitacao.getPrazoMeses());
    }


    }
