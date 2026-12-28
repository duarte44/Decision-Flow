package br.com.decisionflow.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

// Centralizar a conversão das exceções dos controllers em respostas no formato ErroResponseDTO
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ===== 404 =====

    // Tratar a busca por uma solicitação ou um resultado que não existe
    @ExceptionHandler(SolicitacaoNaoEncontradaException.class)
    public ResponseEntity<ErroResponseDTO> tratarSolicitacaoNaoEncontrada(SolicitacaoNaoEncontradaException ex) {
        return montarErro(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of());
    }

    // ===== 400 =====

    // Tratar as violações das validações do corpo da requisição, acionadas por @Valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> tratarErroValidacao(MethodArgumentNotValidException ex) {

        // Agrupar as mensagens de validação por campo
        Map<String, String> erros = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (mensagem1, mensagem2) -> mensagem1 + "; " + mensagem2
                ));

        return montarErro(HttpStatus.BAD_REQUEST, "Erro de validação", erros);
    }

    // Tratar restrições nos parâmetros do controller, como rendaMinima negativa
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErroResponseDTO> tratarValidacaoParametros(HandlerMethodValidationException ex) {

        // Agrupar por nome do parâmetro e unir com ponto e vírgula as violações do mesmo parâmetro
        Map<String, String> erros = new HashMap<>();
        ex.getParameterValidationResults().forEach(resultado ->
                resultado.getResolvableErrors().forEach(erro ->
                        erros.merge(
                                resultado.getMethodParameter().getParameterName(),
                                erro.getDefaultMessage(),
                                (mensagem1, mensagem2) -> mensagem1 + "; " + mensagem2
                        )
                )
        );

        // Preservar o status da exceção: parâmetros de entrada inválidos geram HTTP 400
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return montarErro(status, "Erro na validação dos parâmetros", erros);
    }

    // Tratar falhas na conversão de parâmetros, como um ID textual recebido no lugar de Long
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponseDTO> tratarErroDeTipoDeArgumento(MethodArgumentTypeMismatchException ex) {
        String mensagem = "Valor inválido para o parâmetro '%s': %s".formatted(ex.getName(), ex.getValue());
        return montarErro(HttpStatus.BAD_REQUEST, mensagem, Map.of());
    }

    // Tratar corpo ausente, JSON malformado ou valor incompatível com o tipo do campo
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        return montarErro(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido ou mal formatado.", Map.of());
    }

    // Tratar argumentos inválidos, como os rejeitados pelas validações de domínio
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponseDTO> tratarErroDeArgumento(IllegalArgumentException ex) {
        return montarErro(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    // ===== Rede de segurança =====

    // Tratar tudo o que nenhum handler acima tratou; o Spring sempre escolhe o handler mais específico
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDTO> tratarErroInesperado(Exception ex) {

        // 1. Exceções do próprio Spring já sabem o status certo (404 de rota inexistente, 405, 415...)
        if (ex instanceof ErrorResponse errorResponse) {
            HttpStatus status = HttpStatus.valueOf(errorResponse.getStatusCode().value());
            return montarErro(status, status.getReasonPhrase(), Map.of());
        }

        // 2. Qualquer outra coisa é falha de verdade: detalhes só no log, mensagem neutra para o cliente
        log.error("Erro inesperado", ex);
        return montarErro(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor.", Map.of());
    }

    // ===== Apoio =====

    // Montar a resposta de erro padrão da API com o status, a mensagem e os erros por campo
    private ResponseEntity<ErroResponseDTO> montarErro(HttpStatus status, String mensagem, Map<String, String> erros) {
        return ResponseEntity.status(status)
                .body(new ErroResponseDTO(
                        status.value(),
                        status.getReasonPhrase(),
                        mensagem,
                        LocalDateTime.now(),
                        erros
                ));
    }
}