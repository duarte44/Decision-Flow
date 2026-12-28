package br.com.decisionflow.service;

import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dominio.StatusDecisao;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MotorDeDecisaoTest {

    // Instanciar o motor diretamente, pois a regra não depende do Spring
    private final MotorDeDecisao motor = new MotorDeDecisao();

    // Cada linha: renda, valor solicitado, prazo, status esperado e justificativa esperada
    // Limites: aprovação até 4x a renda e parcela de 30%; reprovação acima de 6x a renda ou parcela de 50%
    @ParameterizedTest
    @CsvSource({
            "3000, 6000, 12, APROVADA, Solicitação aprovada",                                                    // Crédito e parcela bem abaixo dos limites
            "3000, 12000, 20, APROVADA, Solicitação aprovada",                                                   // Crédito igual ao limite de 4x a renda
            "3000, 9000, 10, APROVADA, Solicitação aprovada",                                                    // Parcela igual ao limite de 30% da renda
            "3500, 15000, 24, ANALISE_MANUAL, Valor solicitado acima de 4 vezes a renda",                        // Crédito acima de 4x a renda
            "3000, 18000, 12, ANALISE_MANUAL, Valor solicitado acima de 4 vezes a renda",                         // Crédito e parcela iguais aos limites de reprovação
            "3000, 9000, 9, ANALISE_MANUAL, Parcela acima de 30% da renda",                                      // Parcela acima de 30% da renda
            "3000, 9000.10, 10, ANALISE_MANUAL, Parcela acima de 30% da renda",                                  // Parcela um centavo acima de 30% da renda
            "3000, 21000, 24, REPROVADA, Valor solicitado acima de 6 vezes a renda",                             // Crédito acima de 6x a renda
            "1200, 6000, 3, REPROVADA, Parcela acima de 50% da renda",                                           // Parcela acima de 50% da renda
            "3000, 18000.10, 12, REPROVADA, Valor solicitado acima de 6 vezes a renda",                          // Crédito dez centavos acima de 6x a renda
            "3000, 21000, 6, REPROVADA, Valor solicitado acima de 6 vezes a renda",                              // Crédito e parcela acima da reprovação: a justificativa cita o crédito
            "3000, 15000, 12, ANALISE_MANUAL, Valor solicitado acima de 4 vezes a renda",                        // Crédito e parcela na faixa manual: a justificativa cita o crédito

    })
    void deveDecidirConformeAsRegras(BigDecimal renda, BigDecimal valor, int prazo, StatusDecisao esperado, String justificativa) {
        // Arrange
        var solicitacao = new SolicitacaoCredito(renda, valor, prazo);

        // Act
        var resultado = this.motor.analise(solicitacao);

        // Assert
        // Verificar se o status e a justificativa correspondem à regra aplicada
        assertEquals(esperado, resultado.getStatus());
        assertEquals(justificativa, resultado.getJustificativa());
    }


}