package br.com.decisionflow.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SolicitacaoPatchDTO(
        @Positive(message = "A renda mensal deve ser maior que zero")
        BigDecimal rendaMensal,

        @Positive(message = "O valor solicitado deve ser maior que zero")
        BigDecimal valorSolicitado,

        @NotNull(message = "Prazo em meses deve ter valor positivo")
        Integer prazoMeses) {
}
