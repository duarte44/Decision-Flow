package br.com.decisionflow.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SolicitacaoRequestDTO(

        @NotNull(message = "A renda mensal é obrigatória")
        @Positive(message = "A renda mensal deve ser maior que zero")
        BigDecimal rendaMensal,

        @NotNull(message = "O valor solicitado é obrigatório")
        @Positive(message = "O valor solicitado deve ser maior que zero")
        BigDecimal valorSolicitado,

        @NotNull(message = "O prazo em meses é obrigatório")
        @Positive(message = "O prazo em meses deve ser maior que zero")
        Integer prazoMeses) {
}
