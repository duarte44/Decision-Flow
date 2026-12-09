package br.com.decisionflow.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErroResponseDTO(int status, String erro, String mensagem, LocalDateTime timestamp, Map<String, String> erros) {
}
