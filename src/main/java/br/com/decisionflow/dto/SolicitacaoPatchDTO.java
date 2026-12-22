package br.com.decisionflow.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// O domínio aceita alterações parciais, mas @NotNull exige os três campos no PATCH.
public record SolicitacaoPatchDTO(
        @Positive(message = "A renda mensal deve ser maior que zero")
        @NotNull(message = "Renda deve ter valor positivo")
        BigDecimal rendaMensal,

        @Positive(message = "O valor solicitado deve ser maior que zero")
        @NotNull(message = "Valor solicitado deve ter valor positivo")
        BigDecimal valorSolicitado,

        @NotNull(message = "Prazo em meses deve ter valor positivo")
        @Positive(message = "Prazo em meses deve ser positivo")
        Integer prazoMeses) {
}
