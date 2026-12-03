package br.com.decisionflow.controller;

import br.com.decisionflow.dominio.ResultadoAnalise;
import br.com.decisionflow.dominio.SolicitacaoCredito;
import br.com.decisionflow.dto.ResultadoResponseDTO;
import br.com.decisionflow.dto.SolicitacaoRequestDTO;
import br.com.decisionflow.service.MotorDeDecisao;
import br.com.decisionflow.service.SolicitacaoService;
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
    public ResultadoResponseDTO processarSolicitacao(@RequestBody SolicitacaoRequestDTO solicitacaoCredito){
        return solicitacaoService.processarSolicitacao(solicitacaoCredito);
    }

    @GetMapping
    public List<ResultadoResponseDTO> listResultados(){
        return solicitacaoService.listarSolicitacoes();
    }

    @GetMapping("/{id}")
    public ResultadoResponseDTO buscaPorId(@PathVariable Long id){
        return solicitacaoService.buscarPorId(id);
    }

}
