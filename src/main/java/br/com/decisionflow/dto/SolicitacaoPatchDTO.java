package br.com.decisionflow.dto;

import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// Dados opcionais da atualização parcial; valores nulos mantêm os dados atuais.
public record SolicitacaoPatchDTO(
        @Positive(message = "A renda mensal deve ser maior que zero")
        BigDecimal rendaMensal,

        @Positive(message = "O valor solicitado deve ser maior que zero")
        BigDecimal valorSolicitado,

        @Positive(message = "O prazo em meses deve ser maior que zero")
        Integer prazoMeses) {
}
