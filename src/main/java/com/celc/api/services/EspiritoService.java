package com.celc.api.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Espirito.EspiritoRequestDTO;
import com.celc.api.dtos.Espirito.EspiritoResponseDTO;
import com.celc.api.models.Espirito;
import com.celc.api.repositories.EspiritoRepository;
import com.celc.api.repositories.ProdutoRepository;

@Service
public class EspiritoService {

    @Autowired
    private EspiritoRepository espiritoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<EspiritoResponseDTO> listar() {
        return espiritoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EspiritoResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscar(id));
    }

    @Transactional
    public EspiritoResponseDTO criar(EspiritoRequestDTO dto) {
        String nome = validarNome(dto);

        if (espiritoRepository.existsByNomeIgnoreCase(nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um espírito com este nome");
        }

        Espirito espirito = new Espirito();
        espirito.setNome(nome);

        return toResponseDTO(espiritoRepository.save(espirito));
    }

    @Transactional
    public EspiritoResponseDTO atualizar(Long id, EspiritoRequestDTO dto) {
        Espirito espirito = buscar(id);
        String nome = validarNome(dto);

        if (espiritoRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um espírito com este nome");
        }

        espirito.setNome(nome);

        return toResponseDTO(espiritoRepository.save(espirito));
    }

    @Transactional
    public void deletar(Long id) {
        if (!espiritoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Espírito não encontrado");
        }

        if (produtoRepository.existsByEspiritoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Espírito não pode ser removido pois está vinculado a um produto");
        }

        espiritoRepository.deleteById(id);
    }

    private Espirito buscar(Long id) {
        return espiritoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espírito não encontrado"));
    }

    private String validarNome(EspiritoRequestDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome é obrigatório");
        }
        return dto.getNome().trim();
    }

    private EspiritoResponseDTO toResponseDTO(Espirito espirito) {
        EspiritoResponseDTO response = new EspiritoResponseDTO();
        response.setId(espirito.getId());
        response.setNome(espirito.getNome());
        return response;
    }
}
