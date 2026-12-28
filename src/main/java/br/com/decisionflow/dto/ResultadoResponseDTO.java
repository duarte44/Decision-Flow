package br.com.decisionflow.dto;

import br.com.decisionflow.dominio.StatusDecisao;
import io.swagger.v3.oas.annotations.media.Schema;

// Resultado devolvido pela API, com os IDs do resultado e da solicitação.
public record ResultadoResponseDTO(

        @Schema(description = "ID do resultado da análise. Não é o ID usado nas rotas", example = "1")
        Long id,

        @Schema(description = "ID da solicitação. É o valor usado como {id} nas rotas", example = "1")
        Long idSolicitacao,

        @Schema(description = "Decisão do motor de crédito", example = "APROVADA")
        StatusDecisao status,

        @Schema(description = "Motivo da decisão, conforme a primeira regra atendida", example = "Solicitação aprovada")
        String justificativa) {
}
