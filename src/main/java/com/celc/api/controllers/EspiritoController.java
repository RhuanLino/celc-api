package com.celc.api.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.celc.api.dtos.Espirito.EspiritoRequestDTO;
import com.celc.api.dtos.Espirito.EspiritoResponseDTO;
import com.celc.api.services.EspiritoService;

@RestController
@RequestMapping("/espiritos")
public class EspiritoController {

    @Autowired
    private EspiritoService espiritoService;

    @GetMapping
    public ResponseEntity<List<EspiritoResponseDTO>> listar() {
        return ResponseEntity.ok(espiritoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EspiritoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(espiritoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EspiritoResponseDTO> criar(@RequestBody EspiritoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(espiritoService.criar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EspiritoResponseDTO> atualizar(@PathVariable Long id, @RequestBody EspiritoRequestDTO dto) {
        return ResponseEntity.ok(espiritoService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        espiritoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
