package br.com.decisionflow.dto;

import java.time.LocalDateTime;

public record ErroResponseDTO(int status, String erro, String message, LocalDateTime timestamp) {
}
