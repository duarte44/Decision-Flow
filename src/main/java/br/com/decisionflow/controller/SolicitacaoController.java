package br.com.decisionflow.controller;

import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.dto.SolicitacaoPatchDTO;
import br.com.decisionflow.dto.SolicitacaoRequestDTO;
import br.com.decisionflow.service.SolicitacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/solicitacoes")
public class SolicitacaoController {
    private final SolicitacaoService solicitacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @PostMapping
    public ResultadoResponseDTO processarSolicitacao(@Valid @RequestBody SolicitacaoRequestDTO solicitacaoCredito) {
        // Criar a solicitação e retornar o resultado da análise
        return solicitacaoService.processarSolicitacao(solicitacaoCredito);
    }

    @GetMapping
    public List<ResultadoResponseDTO> listResultados() {
        // Retornar os resultados das solicitações cadastradas
        return solicitacaoService.listarSolicitacoes();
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
