package br.com.decisionflow.service;

import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dominio.StatusDecisao;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MotorDeDecisaoTest {

    private final MotorDeDecisao motor = new MotorDeDecisao();

    @ParameterizedTest
    @CsvSource({
            "3000, 6000, 12, APROVADA, Solicitação aprovada",
            "3000, 12000, 20, APROVADA, Solicitação aprovada",
            "3000, 9000, 12, APROVADA, Solicitação aprovada",
            "3500, 15000, 24, ANALISE_MANUAL, Analise Manual",
            "3000, 18000, 12, ANALISE_MANUAL, Analise Manual",
            "3000, 9000, 9, ANALISE_MANUAL, Analise Manual",
            "3000, 9000.10, 10, ANALISE_MANUAL, Analise Manual",
            "3000, 21000, 24, REPROVADA, Solicitação Negada",
            "1200, 6000, 3, REPROVADA, Solicitação Negada",
            "3000, 18000.10, 12, REPROVADA, Solicitação Negada",

    })
    void deveDecidirConformeAsRegras(BigDecimal renda, BigDecimal valor, int prazo, StatusDecisao esperado, String justificativa) {
        var solicitacao = new SolicitacaoCredito(renda, valor, prazo);
        var resultado = this.motor.analise(solicitacao);
        assertEquals(esperado, resultado.getStatus());
        assertEquals(justificativa, resultado.getJustificativa());
    }


}