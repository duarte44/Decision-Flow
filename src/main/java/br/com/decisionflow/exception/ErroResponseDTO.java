package br.com.decisionflow.exception;

import java.time.LocalDateTime;
import java.util.Map;

// Detalhes do erro da API; erros reúne as mensagens de validação por campo.
public record ErroResponseDTO(int status, String erro, String mensagem, LocalDateTime timestamp, Map<String, String> erros) {
}
