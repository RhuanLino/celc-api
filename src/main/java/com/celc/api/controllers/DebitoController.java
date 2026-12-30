package com.celc.api.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.celc.api.dtos.Debito.DebitoResponseDTO;
import com.celc.api.dtos.Debito.PagamentoDebitoRequestDTO;
import com.celc.api.models.types.StatusDebito;
import com.celc.api.services.DebitoService;

@RestController
@RequestMapping("/debitos")
public class DebitoController {

    @Autowired
    private DebitoService debitoService;

    @GetMapping
    public ResponseEntity<List<DebitoResponseDTO>> listar(@RequestParam(required = false) Long compradorId,
                                                          @RequestParam(required = false) StatusDebito status) {
        return ResponseEntity.ok(debitoService.listar(compradorId, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DebitoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(debitoService.buscarPorId(id));
    }

    @PostMapping("/{id}/pagamentos")
    public ResponseEntity<DebitoResponseDTO> receber(@PathVariable Long id, @RequestBody PagamentoDebitoRequestDTO dto) {
        return ResponseEntity.ok(debitoService.receber(id, dto));
    }
}
