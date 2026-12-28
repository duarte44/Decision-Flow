package br.com.decisionflow.controller;

import br.com.decisionflow.dominio.StatusDecisao;
import br.com.decisionflow.dto.PaginacaoResponseDTO;
import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.dto.SolicitacaoPatchDTO;
import br.com.decisionflow.dto.SolicitacaoRequestDTO;
import br.com.decisionflow.service.SolicitacaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/solicitacoes")
public class SolicitacaoController {
    private final SolicitacaoService solicitacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }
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


    @GetMapping
    public PaginacaoResponseDTO<ResultadoResponseDTO> listResultados(
            // Usar a primeira página, com 5 resultados por ID crescente, quando os parâmetros forem omitidos
            @PageableDefault(page = 0, size = 5, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable,
            // Filtrar pelo status apenas quando ele for informado
            @RequestParam(name = "status", required = false) StatusDecisao status,
            // Aceitar renda mínima igual a zero ou ausente; rejeitar valores negativos
            @PositiveOrZero(message = "A renda mínima não pode ser negativa")
            @RequestParam(name = "rendaMinima", required = false) BigDecimal rendaMinima) {

        // Consultar os resultados combinando os filtros com a paginação e a ordenação recebidas
        var paginaResultados = solicitacaoService.listarSolicitacoes(pageable, status, rendaMinima);

        // Expor o conteúdo e os metadados no formato de paginação definido pela API
        return new PaginacaoResponseDTO<>(paginaResultados);
    }

    @GetMapping("/{id}")
    public ResultadoResponseDTO buscaPorId(@PathVariable Long id) {
        // Retornar o resultado pelo ID da solicitação
        return solicitacaoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ResultadoResponseDTO atualizaSolicitacao(@PathVariable Long id, @Valid @RequestBody SolicitacaoRequestDTO solicitacaoCredito) {
        // Substituir os dados da solicitação e retornar a nova análise
        return solicitacaoService.atualizarSolicitacao(id, solicitacaoCredito);
    }

    @PatchMapping("/{id}")
    public ResultadoResponseDTO atualizaDadosParcial(@PathVariable Long id, @Valid @RequestBody SolicitacaoPatchDTO solicitacaoPatchDTO) {
        // Atualizar os dados informados e retornar a nova análise
        return solicitacaoService.atualizarSolicitacaoParcialmente(id, solicitacaoPatchDTO);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirSolicitacao(@PathVariable Long id) {
        // Excluir a solicitação e responder sem conteúdo
        solicitacaoService.excluirSolicitacao(id);
    }


}
