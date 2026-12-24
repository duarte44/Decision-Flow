package br.com.decisionflow.service;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dominio.StatusDecisao;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Aplica as regras de crédito em ordem: reprovação, análise manual e aprovação.
// As justificativas são devolvidas pela API e estão documentadas no README.
@Service
public class MotorDeDecisao {

    public ResultadoAnalise analise(SolicitacaoCredito solicitacaoCredito) {

        // A reprovação tem prioridade quando um critério indica análise manual e o outro indica reprovação.
        BigDecimal valorSolicitado = solicitacaoCredito.getValorSolicitado();
        BigDecimal rendaMensal = solicitacaoCredito.getRendaMensal();
        int prazoMeses = solicitacaoCredito.getPrazoMeses();

        // As comparações usam a parcela sem juros já arredondada para centavos.
        BigDecimal valorParcelaMensal = valorSolicitado
                .divide(BigDecimal.valueOf(prazoMeses), 2, RoundingMode.HALF_UP);

        // Definir os limites de reprovação: crédito de 6 vezes a renda e parcela de 50%
        BigDecimal limiteCreditoReprovacao = rendaMensal.multiply(BigDecimal.valueOf(6));

        BigDecimal limiteParcelaReprovacao = rendaMensal.multiply(new BigDecimal("0.50"));

        // Atingir exatamente um limite de reprovação ainda permite a análise manual.
        if(valorSolicitado.compareTo(limiteCreditoReprovacao) > 0
                || valorParcelaMensal.compareTo(limiteParcelaReprovacao) > 0){

            ResultadoAnalise resultadoAnaliseNegada = new ResultadoAnalise(
                    StatusDecisao.REPROVADA,
                    "Solicitação Negada",
                    solicitacaoCredito);

            return resultadoAnaliseNegada;

        }

        // Definir os limites de aprovação: crédito de 4 vezes a renda e parcela de 30%
        BigDecimal limiteCreditoAprovacao = rendaMensal.multiply(BigDecimal.valueOf(4));

        BigDecimal limiteParcelaAprovacao = rendaMensal.multiply(new BigDecimal("0.30"));

        // Encaminhar para análise manual se ultrapassar algum limite de aprovação
        if(valorSolicitado.compareTo(limiteCreditoAprovacao) > 0
                || valorParcelaMensal.compareTo(limiteParcelaAprovacao) > 0){

            ResultadoAnalise resultadoAnaliseManual = new ResultadoAnalise(StatusDecisao.ANALISE_MANUAL, "Analise Manual", solicitacaoCredito);
            return resultadoAnaliseManual;

        }

        // Aprovar quando o crédito e a parcela estiverem dentro dos limites, incluindo a igualdade
        ResultadoAnalise resultadoAnaliseAprovada = new ResultadoAnalise(
                StatusDecisao.APROVADA,
                "Solicitação aprovada",
                solicitacaoCredito);
        return resultadoAnaliseAprovada;
    }

}