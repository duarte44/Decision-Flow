package br.com.decisionflow.dto;

import java.math.BigDecimal;

public record SolicitacaoRequestDTO(BigDecimal rendaMensal, BigDecimal valorSolicitado, int prazoMeses) {
}
