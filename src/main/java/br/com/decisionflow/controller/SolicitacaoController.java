package br.com.decisionflow.controller;

import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.dto.SolicitacaoPatchDTO;
import br.com.decisionflow.dto.SolicitacaoRequestDTO;
import br.com.decisionflow.service.SolicitacaoService;
import jakarta.validation.Valid;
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
        return solicitacaoService.processarSolicitacao(solicitacaoCredito);
    }

    @GetMapping
    public List<ResultadoResponseDTO> listResultados() {
        return solicitacaoService.listarSolicitacoes();
    }

    @GetMapping("/{id}")
    public ResultadoResponseDTO buscaPorId(@PathVariable Long id) {
        return solicitacaoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ResultadoResponseDTO atualizaSolicitacao(@PathVariable Long id, @Valid @RequestBody SolicitacaoRequestDTO solicitacaoCredito) {
        return solicitacaoService.atualizarSolicitacao(id, solicitacaoCredito);
    }

    @PatchMapping("/{id}")
    public ResultadoResponseDTO atualizaDadosParcial(@PathVariable Long id, @Valid @RequestBody SolicitacaoPatchDTO solicitacaoPatchDTO) {
        return solicitacaoService.atualizarSolicitacaoParcialmente(id, solicitacaoPatchDTO);
    }


}
