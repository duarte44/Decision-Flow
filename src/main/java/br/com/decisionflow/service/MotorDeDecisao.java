package br.com.decisionflow.service;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dominio.StatusDecisao;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Decide se uma solicitação de crédito é reprovada, vai para análise manual ou é aprovada.
 *
 * <p>Dois critérios são comparados com a renda mensal: o valor solicitado e a parcela.
 * Cada um tem dois limites, que formam três faixas:
 * <ul>
 *   <li>até o limite de aprovação (4x a renda; parcela de 30%): atende à aprovação automática;</li>
 *   <li>acima do limite de aprovação, até o de reprovação: exige análise manual;</li>
 *   <li>acima do limite de reprovação (6x a renda; parcela de 50%): reprova.</li>
 * </ul>
 *
 * <p>Vale a pior faixa entre os dois critérios. Um valor igual ao limite não o ultrapassa.
 *
 * <p>As justificativas fazem parte da resposta da API: ao alterar um texto, atualize também
 * a tabela da seção "Regras do motor de decisão" do README.
 */
@Service
public class MotorDeDecisao {

    // Limites do valor solicitado, em número de rendas mensais
    private static final BigDecimal MULTIPLICADOR_CREDITO_APROVACAO = new BigDecimal("4");
    private static final BigDecimal MULTIPLICADOR_CREDITO_REPROVACAO = new BigDecimal("6");

    // Limites da parcela, como fração da renda mensal (0.30 = 30%)
    private static final BigDecimal PERCENTUAL_PARCELA_APROVACAO = new BigDecimal("0.30");
    private static final BigDecimal PERCENTUAL_PARCELA_REPROVACAO = new BigDecimal("0.50");

    /**
     * Avalia as regras em ordem e devolve o resultado da primeira que se aplicar.
     * Por isso, a justificativa cita um único motivo, mesmo que outros limites também
     * tenham sido ultrapassados. O resultado é apenas criado aqui; quem o salva é o serviço.
     */
    public ResultadoAnalise analise(SolicitacaoCredito solicitacaoCredito) {

        BigDecimal valorSolicitado = solicitacaoCredito.getValorSolicitado();
        BigDecimal rendaMensal = solicitacaoCredito.getRendaMensal();
        int prazoMeses = solicitacaoCredito.getPrazoMeses();

        // Calcular a parcela sem juros, arredondada para centavos. As regras usam esse valor arredondado,
        // então uma diferença menor que meio centavo acima do limite não muda a decisão.
        BigDecimal valorParcelaMensal = valorSolicitado
                .divide(BigDecimal.valueOf(prazoMeses), 2, RoundingMode.HALF_UP);

        // ===== Reprovação =====
        // Vem antes da análise manual: basta um critério nesta faixa para reprovar, mesmo que o outro esteja bom.

        BigDecimal limiteCreditoReprovacao = rendaMensal.multiply(MULTIPLICADOR_CREDITO_REPROVACAO);

        BigDecimal limiteParcelaReprovacao = rendaMensal.multiply(PERCENTUAL_PARCELA_REPROVACAO);

        // Regra 1: o valor solicitado passa de 6 vezes a renda
        if(valorSolicitado.compareTo(limiteCreditoReprovacao) > 0) {
            ResultadoAnalise resultadoAnaliseNegada = new ResultadoAnalise(
                    StatusDecisao.REPROVADA,
                    "Valor solicitado acima de 6 vezes a renda",
                    solicitacaoCredito);

            return resultadoAnaliseNegada;
        }

        // Regra 2: o valor solicitado é aceitável, mas a parcela compromete mais de 50% da renda
        if(valorParcelaMensal.compareTo(limiteParcelaReprovacao) > 0){
            ResultadoAnalise resultadoAnaliseNegada = new ResultadoAnalise(
                    StatusDecisao.REPROVADA,
                    "Parcela acima de 50% da renda",
                    solicitacaoCredito);

            return resultadoAnaliseNegada;
        }

        // ===== Análise manual =====
        // Daqui em diante nada reprova, mas ultrapassar um limite de aprovação impede a aprovação automática.

        BigDecimal limiteCreditoAprovacao = rendaMensal.multiply(MULTIPLICADOR_CREDITO_APROVACAO);

        BigDecimal limiteParcelaAprovacao = rendaMensal.multiply(PERCENTUAL_PARCELA_APROVACAO);

        // Regra 3: o valor solicitado passa de 4 vezes a renda, sem passar de 6
        if(valorSolicitado.compareTo(limiteCreditoAprovacao) > 0){
            ResultadoAnalise resultadoAnaliseManual = new ResultadoAnalise(
                    StatusDecisao.ANALISE_MANUAL,
                    "Valor solicitado acima de 4 vezes a renda",
                    solicitacaoCredito);
            return resultadoAnaliseManual;
        }

        // Regra 4: o valor solicitado está dentro de 4 vezes a renda, mas a parcela passa de 30%, sem passar de 50%
        if(valorParcelaMensal.compareTo(limiteParcelaAprovacao) > 0){
            ResultadoAnalise resultadoAnaliseManual = new ResultadoAnalise(
                    StatusDecisao.ANALISE_MANUAL,
                    "Parcela acima de 30% da renda",
                    solicitacaoCredito);
            return resultadoAnaliseManual;
        }

        // ===== Aprovação =====

        // Regra 5: nenhum limite foi ultrapassado (até 4 vezes a renda e parcela de até 30%)
        ResultadoAnalise resultadoAnaliseAprovada = new ResultadoAnalise(
                StatusDecisao.APROVADA,
                "Solicitação aprovada",
                solicitacaoCredito);
        return resultadoAnaliseAprovada;
    }

}