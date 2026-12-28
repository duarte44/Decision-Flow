package br.com.decisionflow.dto;

import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// Dados opcionais da atualização parcial; campos nulos ou omitidos mantêm os valores atuais.
public record SolicitacaoPatchDTO(
        @Positive(message = "A renda mensal deve ser maior que zero")
        BigDecimal rendaMensal,

        @Positive(message = "O valor solicitado deve ser maior que zero")
        BigDecimal valorSolicitado,

        @Positive(message = "Prazo em meses deve ser positivo")
        Integer prazoMeses) {
}
