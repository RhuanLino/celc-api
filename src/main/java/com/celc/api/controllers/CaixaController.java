package com.celc.api.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.celc.api.dtos.Caixa.AbrirCaixaRequestDTO;
import com.celc.api.dtos.Caixa.CaixaResponseDTO;
import com.celc.api.dtos.Caixa.FecharCaixaRequestDTO;
import com.celc.api.dtos.Caixa.MovimentoCaixaRequestDTO;
import com.celc.api.dtos.Caixa.MovimentoCaixaResponseDTO;
import com.celc.api.services.CaixaService;

@RestController
@RequestMapping("/caixas")
public class CaixaController {

    @Autowired
    private CaixaService caixaService;

    @GetMapping
    public ResponseEntity<List<CaixaResponseDTO>> listar() {
        return ResponseEntity.ok(caixaService.listar());
    }

    @GetMapping("/atual")
    public ResponseEntity<CaixaResponseDTO> atual() {
        return ResponseEntity.ok(caixaService.buscarAtual());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CaixaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(caixaService.buscarPorId(id));
    }

    @PostMapping("/abrir")
    public ResponseEntity<CaixaResponseDTO> abrir(@RequestBody AbrirCaixaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(caixaService.abrir(dto));
    }

    @PostMapping("/{id}/movimentos")
    public ResponseEntity<MovimentoCaixaResponseDTO> movimentar(@PathVariable Long id, @RequestBody MovimentoCaixaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(caixaService.movimentar(id, dto));
    }

    @PostMapping("/{id}/fechar")
    public ResponseEntity<CaixaResponseDTO> fechar(@PathVariable Long id, @RequestBody FecharCaixaRequestDTO dto) {
        return ResponseEntity.ok(caixaService.fechar(id, dto));
    }
}
