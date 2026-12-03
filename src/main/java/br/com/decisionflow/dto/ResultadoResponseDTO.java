package br.com.decisionflow.dto;

import br.com.decisionflow.dominio.StatusDecisao;

import java.math.BigDecimal;

public record ResultadoResponseDTO(Long id, Long idSolicitacao, StatusDecisao status , String justificativa) {
}
