package com.celc.api.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Marca.MarcaRequestDTO;
import com.celc.api.dtos.Marca.MarcaResponseDTO;
import com.celc.api.models.Marca;
import com.celc.api.repositories.MarcaRepository;
import com.celc.api.repositories.ProdutoRepository;

@Service
public class MarcaService {

    @Autowired
    private MarcaRepository marcaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<MarcaResponseDTO> listar() {
        return marcaRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public MarcaResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscar(id));
    }

    @Transactional
    public MarcaResponseDTO criar(MarcaRequestDTO dto) {
        String nome = validarNome(dto);

        if (marcaRepository.existsByNomeIgnoreCase(nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma marca com este nome");
        }

        Marca marca = new Marca();
        marca.setNome(nome);
        marca.setRamo(dto.getRamo());
        marca.setCnpj(dto.getCnpj());

        return toResponseDTO(marcaRepository.save(marca));
    }

    @Transactional
    public MarcaResponseDTO atualizar(Long id, MarcaRequestDTO dto) {
        Marca marca = buscar(id);
        String nome = validarNome(dto);

        if (marcaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma marca com este nome");
        }

        marca.setNome(nome);
        marca.setRamo(dto.getRamo());
        marca.setCnpj(dto.getCnpj());

        return toResponseDTO(marcaRepository.save(marca));
    }

    @Transactional
    public void deletar(Long id) {
        if (!marcaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Marca não encontrada");
        }

        if (produtoRepository.existsByMarcaId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Marca não pode ser removida pois está vinculada a um produto");
        }

        marcaRepository.deleteById(id);
    }

    private Marca buscar(Long id) {
        return marcaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Marca não encontrada"));
    }

    private String validarNome(MarcaRequestDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome é obrigatório");
        }
        return dto.getNome().trim();
    }

    private MarcaResponseDTO toResponseDTO(Marca marca) {
        MarcaResponseDTO response = new MarcaResponseDTO();
        response.setId(marca.getId());
        response.setNome(marca.getNome());
        response.setRamo(marca.getRamo());
        response.setCnpj(marca.getCnpj());
        return response;
    }
}
