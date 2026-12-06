package com.celc.api.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Autor.AutorRequestDTO;
import com.celc.api.dtos.Autor.AutorResponseDTO;
import com.celc.api.models.Autor;
import com.celc.api.repositories.AutorRepository;
import com.celc.api.repositories.ProdutoRepository;

@Service
public class AutorService {

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<AutorResponseDTO> listar() {
        return autorRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public AutorResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscar(id));
    }

    @Transactional
    public AutorResponseDTO criar(AutorRequestDTO dto) {
        String nome = validarNome(dto);

        if (autorRepository.existsByNomeIgnoreCase(nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um autor com este nome");
        }

        Autor autor = new Autor();
        autor.setNome(nome);

        return toResponseDTO(autorRepository.save(autor));
    }

    @Transactional
    public AutorResponseDTO atualizar(Long id, AutorRequestDTO dto) {
        Autor autor = buscar(id);
        String nome = validarNome(dto);

        if (autorRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um autor com este nome");
        }

        autor.setNome(nome);

        return toResponseDTO(autorRepository.save(autor));
    }

    @Transactional
    public void deletar(Long id) {
        if (!autorRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Autor não encontrado");
        }

        if (produtoRepository.existsByAutorId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Autor não pode ser removido pois está vinculado a um produto");
        }

        autorRepository.deleteById(id);
    }

    private Autor buscar(Long id) {
        return autorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Autor não encontrado"));
    }

    private String validarNome(AutorRequestDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome é obrigatório");
        }
        return dto.getNome().trim();
    }

    private AutorResponseDTO toResponseDTO(Autor autor) {
        AutorResponseDTO response = new AutorResponseDTO();
        response.setId(autor.getId());
        response.setNome(autor.getNome());
        return response;
    }
}
