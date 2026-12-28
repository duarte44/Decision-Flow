package br.com.decisionflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// Dados obrigatórios para criar ou substituir uma solicitação de crédito.
// Os exemplos de @Schema preenchem o corpo da requisição no "Try it out" do Swagger; não são valores padrão da API.
public record SolicitacaoRequestDTO(

        @Schema(description = "Renda mensal", example = "3000.00")
        @NotNull(message = "A renda mensal é obrigatória")
        @Positive(message = "A renda mensal deve ser maior que zero")
        BigDecimal rendaMensal,

        @Schema(description = "Valor solicitado", example = "6000.00")
        @NotNull(message = "O valor solicitado é obrigatório")
        @Positive(message = "O valor solicitado deve ser maior que zero")
        BigDecimal valorSolicitado,

        @Schema(description = "Prazo em meses", example = "12")
        @NotNull(message = "O prazo em meses é obrigatório")
        @Positive(message = "O prazo em meses deve ser maior que zero")
        Integer prazoMeses) {
}
