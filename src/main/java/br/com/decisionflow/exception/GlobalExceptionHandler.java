package br.com.decisionflow.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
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
    
    private static final HttpStatus badRequest = HttpStatus.BAD_REQUEST;

    // Tratar as exceções sem tratamento específico; o Spring escolhe sempre o handler mais próximo do tipo lançado
    @ExceptionHandler(Exception .class)
    public ResponseEntity<ErroResponseDTO> tratarErroInesperado(
            Exception erro) {

        // Registrar os detalhes apenas no log, sem expor informações internas ao cliente
        log.error("Erro inesperado", erro);

        // A falha inesperada corresponde ao status HTTP 500.
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        // A mensagem geral descreve a falha. O mapa de erros por campo fica vazio.
        return ResponseEntity.status(status)
                .body(new ErroResponseDTO(
                        status.value(),
                        status.getReasonPhrase(),
                        "Erro interno no servidor.",
                        LocalDateTime.now(),
                        Map.of()
                ));

    }

    // Tratar a busca por uma solicitação ou um resultado que não existe
    @ExceptionHandler(SolicitacaoNaoEncontradaException.class)
    public ResponseEntity<ErroResponseDTO> tratarSolicitacaoNaoEncontrada(SolicitacaoNaoEncontradaException ex) {

        // Responder com HTTP 404 e a mensagem da solicitação não encontrada        
        return montarErro(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of());
        

    }

    // Tratar as violações das validações do corpo da requisição, acionadas por @Valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> tratarErroValidacao(
            MethodArgumentNotValidException ex) {

        // Agrupar as mensagens de validação por campo
        Map<String, String> erros = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (mensagem1, mensagem2) -> mensagem1 + "; " + mensagem2
                ));


        // Montar a resposta com os detalhes dos campos inválidos
        ErroResponseDTO erro = new ErroResponseDTO(
                badRequest.value(),
                badRequest.getReasonPhrase(),
                "Erro de validação",
                LocalDateTime.now(),
                erros
        );

        // Responder com HTTP 400 para indicar dados inválidos
        return ResponseEntity
                .status(badRequest)
                .body(erro);
    }

    // Tratar falhas na conversão de parâmetros, como um ID textual recebido no lugar de Long
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponseDTO> tratarErroDeTipoDeArgumento(
            MethodArgumentTypeMismatchException erro) {

        // O erro de entrada corresponde ao status HTTP 400.
        // A mensagem geral descreve a falha. O mapa de erros por campo fica vazio.
        return ResponseEntity.status(badRequest)
                .body(new ErroResponseDTO(
                        badRequest.value(),
                        badRequest.getReasonPhrase(),
                        "Valor inválido para o parâmetro '%s': %s"
                                .formatted(erro.getName(), erro.getValue()),
                        LocalDateTime.now(),
                        Map.of()
                ));

    }

    // Tratar argumentos inválidos, como os rejeitados pelas validações de domínio.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponseDTO> tratarErroDeArgumento(
            IllegalArgumentException erro) {

        // A mensagem geral descreve a falha. O mapa de erros por campo fica vazio.
        return ResponseEntity.status(badRequest)
                .body(new ErroResponseDTO(
                        badRequest.value(),
                        badRequest.getReasonPhrase(),
                        erro.getMessage(),
                        LocalDateTime.now(),
                        Map.of()
                ));

    }

    // Tratar restrições nos parâmetros do controller, como rendaMinima negativa
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErroResponseDTO> tratarValidacaoParametros(
            HandlerMethodValidationException ex) {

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
        HttpStatus status = HttpStatus.valueOf(
                ex.getStatusCode().value()
        );

        // Manter o contrato de erro da API, incluindo os detalhes dos parâmetros inválidos
        return ResponseEntity.status(status)
                .body(new ErroResponseDTO(
                        status.value(),
                        status.getReasonPhrase(),
                        "Erro na validação dos parâmetros",
                        LocalDateTime.now(),
                        erros
                ));
    }

    // Tratar corpo ausente, JSON malformado ou valor incompatível com o tipo do campo
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> tratarCorpoInvalido(
            HttpMessageNotReadableException erro) {



        // A mensagem geral descreve a falha. O mapa de erros por campo fica vazio.
        return ResponseEntity.status(badRequest)
                .body(new ErroResponseDTO(
                        badRequest.value(),
                        badRequest.getReasonPhrase(),
                        "Corpo da requisição inválido ou mal formatado.",
                        LocalDateTime.now(),
                        Map.of()
                ));

    }

    // Montar a resposta de erro padrão da API com o status, a mensagem e os erros por campo
    private ResponseEntity<ErroResponseDTO> montarErro(HttpStatus status, String mensagem, Map<String, String> erros){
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
