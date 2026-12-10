package br.com.decisionflow.dto;

import br.com.decisionflow.dominio.StatusDecisao;

import java.math.BigDecimal;

// Resultado devolvido pela API, com os IDs do resultado e da solicitação.
public record ResultadoResponseDTO(Long id, Long idSolicitacao, StatusDecisao status , String justificativa) {
}
