package com.celc.api.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Genero.GeneroRequestDTO;
import com.celc.api.dtos.Genero.GeneroResponseDTO;
import com.celc.api.models.Genero;
import com.celc.api.repositories.GeneroRepository;
import com.celc.api.repositories.ProdutoRepository;

@Service
public class GeneroService {

    @Autowired
    private GeneroRepository generoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<GeneroResponseDTO> listar() {
        return generoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public GeneroResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscar(id));
    }

    @Transactional
    public GeneroResponseDTO criar(GeneroRequestDTO dto) {
        String nome = validarNome(dto);

        if (generoRepository.existsByNomeIgnoreCase(nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um gênero com este nome");
        }

        Genero genero = new Genero();
        genero.setNome(nome);

        return toResponseDTO(generoRepository.save(genero));
    }

    @Transactional
    public GeneroResponseDTO atualizar(Long id, GeneroRequestDTO dto) {
        Genero genero = buscar(id);
        String nome = validarNome(dto);

        if (generoRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um gênero com este nome");
        }

        genero.setNome(nome);

        return toResponseDTO(generoRepository.save(genero));
    }

    @Transactional
    public void deletar(Long id) {
        if (!generoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Gênero não encontrado");
        }

        if (produtoRepository.existsByGeneroId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Gênero não pode ser removido pois está vinculado a um produto");
        }

        generoRepository.deleteById(id);
    }

    private Genero buscar(Long id) {
        return generoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gênero não encontrado"));
    }

    private String validarNome(GeneroRequestDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome é obrigatório");
        }
        return dto.getNome().trim();
    }

    private GeneroResponseDTO toResponseDTO(Genero genero) {
        GeneroResponseDTO response = new GeneroResponseDTO();
        response.setId(genero.getId());
        response.setNome(genero.getNome());
        return response;
    }
}
