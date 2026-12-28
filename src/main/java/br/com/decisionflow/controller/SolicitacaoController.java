package br.com.decisionflow.controller;

import br.com.decisionflow.dominio.StatusDecisao;
import br.com.decisionflow.dto.PaginacaoResponseDTO;
import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.dto.SolicitacaoPatchDTO;
import br.com.decisionflow.dto.SolicitacaoRequestDTO;
import br.com.decisionflow.exception.ErroResponseDTO;
import br.com.decisionflow.service.SolicitacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

// Expõe as operações de solicitações de crédito; as regras ficam no serviço e no motor de decisão.
// As anotações @Tag, @Operation, @ApiResponses e @Parameter só alimentam o Swagger e não mudam o comportamento da API.
// Por isso, ao mudar um status de resposta, atualize também o @ApiResponse correspondente.
@Tag(name = "Solicitações", description = "Criação, consulta, atualização e exclusão de solicitações de crédito")
@RestController
@RequestMapping("/solicitacoes")
public class SolicitacaoController {
    private final SolicitacaoService solicitacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @Operation(summary = "Cria uma solicitação e retorna a análise de crédito")
    // Nos erros, informar o ErroResponseDTO; sem isso, o Swagger mostraria o modelo da resposta de sucesso
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Solicitação criada e analisada"),
            @ApiResponse(responseCode = "400", description = "Entrada inválida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class)))
    })
    @PostMapping
    public ResponseEntity<ResultadoResponseDTO> processarSolicitacao(
            @Valid @RequestBody SolicitacaoRequestDTO solicitacaoCredito,
            UriComponentsBuilder uriBuilder) {

        // Criar a solicitação e retornar o resultado da análise
        ResultadoResponseDTO resultadoSolicitacao = solicitacaoService.processarSolicitacao(solicitacaoCredito);

        // Montar o endereço da solicitação criada para o cabeçalho Location
        URI uri = uriBuilder.path("/solicitacoes/{id}")
                .buildAndExpand(resultadoSolicitacao.idSolicitacao())
                .toUri();

        // Responder com HTTP 201, o cabeçalho Location e o resultado da análise
        return ResponseEntity.created(uri).body(resultadoSolicitacao);
    }


    @Operation(summary = "Lista os resultados das análises, com paginação e filtros")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de resultados, vazia quando nenhum atende aos filtros"),
            @ApiResponse(responseCode = "400", description = "Entrada inválida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class)))
    })
    @GetMapping
    public PaginacaoResponseDTO<ResultadoResponseDTO> listResultados(
            // Usar a primeira página, com 5 resultados por ID crescente, quando os parâmetros forem omitidos
            @PageableDefault(page = 0, size = 5, sort = "id", direction = Sort.Direction.ASC)
            // Mostrar page, size e sort como campos separados no Swagger, em vez de um único objeto JSON
            @ParameterObject
            Pageable pageable,
            // Filtrar pelo status apenas quando ele for informado
            @RequestParam(name = "status", required = false)
            @Parameter(description = "Filtra pelo status da decisão")
            StatusDecisao status,
            // Aceitar renda mínima igual a zero ou ausente; rejeitar valores negativos
            @PositiveOrZero(message = "A renda mínima não pode ser negativa")
            @RequestParam(name = "rendaMinima", required = false)
            @Parameter(description = "Filtra por renda mensal maior ou igual ao valor informado")
            BigDecimal rendaMinima) {

        // Consultar os resultados combinando os filtros com a paginação e a ordenação recebidas
        var paginaResultados = solicitacaoService.listarSolicitacoes(pageable, status, rendaMinima);

        // Expor o conteúdo e os metadados no formato de paginação definido pela API
        return new PaginacaoResponseDTO<>(paginaResultados);
    }

    @Operation(summary = "Busca o resultado da análise pelo ID da solicitação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultado encontrado"),
            @ApiResponse(responseCode = "400", description = "Entrada inválida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class)))
    })
    @GetMapping("/{id}")
    public ResultadoResponseDTO buscaPorId(@PathVariable Long id) {
        // Retornar o resultado pelo ID da solicitação
        return solicitacaoService.buscarPorId(id);
    }

    @Operation(summary = "Substitui os dados da solicitação e refaz a análise")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitação atualizada e reanalisada"),
            @ApiResponse(responseCode = "400", description = "Entrada inválida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class)))
    })
    @PutMapping("/{id}")
    public ResultadoResponseDTO atualizaSolicitacao(@PathVariable Long id, @Valid @RequestBody SolicitacaoRequestDTO solicitacaoCredito) {
        // Substituir os dados da solicitação e retornar a nova análise
        return solicitacaoService.atualizarSolicitacao(id, solicitacaoCredito);
    }

    @Operation(summary = "Atualiza apenas os campos informados e refaz a análise")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitação atualizada e reanalisada"),
            @ApiResponse(responseCode = "400", description = "Entrada inválida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class)))
    })
    @PatchMapping("/{id}")
    public ResultadoResponseDTO atualizaDadosParcial(@PathVariable Long id, @Valid @RequestBody SolicitacaoPatchDTO solicitacaoPatchDTO) {
        // Atualizar os dados informados e retornar a nova análise
        return solicitacaoService.atualizarSolicitacaoParcialmente(id, solicitacaoPatchDTO);
    }


    @Operation(summary = "Exclui a solicitação e o resultado associado")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Solicitação excluída"),
            @ApiResponse(responseCode = "400", description = "Entrada inválida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponseDTO.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirSolicitacao(@PathVariable Long id) {
        // Excluir a solicitação e responder sem conteúdo
        solicitacaoService.excluirSolicitacao(id);
    }


}
