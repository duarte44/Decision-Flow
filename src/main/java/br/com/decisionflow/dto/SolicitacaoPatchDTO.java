package br.com.decisionflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// Dados opcionais da atualização parcial; campos nulos ou omitidos mantêm os valores atuais.
// Os exemplos de @Schema preenchem o corpo da requisição no "Try it out" do Swagger; não são valores padrão da API.
public record SolicitacaoPatchDTO(

        @Schema(description = "Renda mensal", example = "3000.00")
        @Positive(message = "A renda mensal deve ser maior que zero")
        BigDecimal rendaMensal,

        @Schema(description = "Valor solicitado", example = "6000.00")
        @Positive(message = "O valor solicitado deve ser maior que zero")
        BigDecimal valorSolicitado,

        @Schema(description = "Prazo em meses", example = "12")
        @Positive(message = "Prazo em meses deve ser positivo")
        Integer prazoMeses) {
}
