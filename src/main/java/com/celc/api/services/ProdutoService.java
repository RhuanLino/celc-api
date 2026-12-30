package com.celc.api.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Produto.ProdutoRequestDTO;
import com.celc.api.dtos.Produto.ProdutoResponseDTO;
import com.celc.api.models.Autor;
import com.celc.api.models.Categoria;
import com.celc.api.models.Espirito;
import com.celc.api.models.Genero;
import com.celc.api.models.Marca;
import com.celc.api.models.Produto;
import com.celc.api.repositories.AutorRepository;
import com.celc.api.repositories.CategoriaRepository;
import com.celc.api.repositories.EspiritoRepository;
import com.celc.api.repositories.GeneroRepository;
import com.celc.api.repositories.MarcaRepository;
import com.celc.api.repositories.ProdutoRepository;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private MarcaRepository marcaRepository;

    @Autowired
    private GeneroRepository generoRepository;

    @Autowired
    private EspiritoRepository espiritoRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listar() {
        return produtoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
        return toResponseDTO(produto);
    }

    @Transactional
    public ProdutoResponseDTO criar(ProdutoRequestDTO dto) {
        validar(dto);

        if (produtoRepository.existsByCodigoBarras(dto.getCodigoBarras())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um produto com este código de barras");
        }

        if (dto.getIsbn() != null && produtoRepository.existsByIsbn(dto.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um produto com este ISBN");
        }

        Produto produto = new Produto();
        aplicar(dto, produto);

        return toResponseDTO(produtoRepository.save(produto));
    }

    @Transactional
    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

        validar(dto);

        if (produtoRepository.existsByCodigoBarrasAndIdNot(dto.getCodigoBarras(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um produto com este código de barras");
        }

        if (dto.getIsbn() != null && produtoRepository.existsByIsbnAndIdNot(dto.getIsbn(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um produto com este ISBN");
        }

        aplicar(dto, produto);

        return toResponseDTO(produtoRepository.save(produto));
    }

    @Transactional
    public void deletar(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
        }

        try {
            produtoRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto não pode ser removido pois está vinculado a uma venda");
        }
    }

    private void validar(ProdutoRequestDTO dto) {
        if (dto.getCodigoBarras() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código de barras é obrigatório");
        }

        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome é obrigatório");
        }

        if (dto.getPreco() == null || dto.getPreco().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preço inválido");
        }

        if (dto.getEstoque() == null || dto.getEstoque() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estoque inválido");
        }

        if (dto.getCategoriaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoria é obrigatória");
        }

        if (dto.getMarcaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Marca é obrigatória");
        }
    }

    private void aplicar(ProdutoRequestDTO dto, Produto produto) {
        produto.setCodigoBarras(dto.getCodigoBarras());
        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setPreco(dto.getPreco());
        produto.setEstoque(dto.getEstoque());
        produto.setValidade(dto.getValidade());
        produto.setIsbn(dto.getIsbn());
        produto.setCategoria(buscarCategoria(dto.getCategoriaId()));
        produto.setMarca(buscarMarca(dto.getMarcaId()));
        produto.setGenero(buscarGenero(dto.getGeneroId()));
        produto.setEspirito(buscarEspirito(dto.getEspiritoId()));
        produto.setAutor(buscarAutor(dto.getAutorId()));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoria não encontrada"));
    }

    private Marca buscarMarca(Long id) {
        return marcaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Marca não encontrada"));
    }

    private Genero buscarGenero(Long id) {
        if (id == null) {
            return null;
        }
        return generoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gênero não encontrado"));
    }

    private Espirito buscarEspirito(Long id) {
        if (id == null) {
            return null;
        }
        return espiritoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Espírito não encontrado"));
    }

    private Autor buscarAutor(Long id) {
        if (id == null) {
            return null;
        }
        return autorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor não encontrado"));
    }

    private ProdutoResponseDTO toResponseDTO(Produto produto) {
        ProdutoResponseDTO response = new ProdutoResponseDTO();
        response.setId(produto.getId());
        response.setCodigoBarras(produto.getCodigoBarras());
        response.setNome(produto.getNome());
        response.setDescricao(produto.getDescricao());
        response.setPreco(produto.getPreco());
        response.setEstoque(produto.getEstoque());
        response.setValidade(produto.getValidade());
        response.setIsbn(produto.getIsbn());

        if (produto.getCategoria() != null) {
            response.setCategoriaId(produto.getCategoria().getId());
            response.setCategoriaNome(produto.getCategoria().getNome());
        }

        if (produto.getMarca() != null) {
            response.setMarcaId(produto.getMarca().getId());
            response.setMarcaNome(produto.getMarca().getNome());
        }

        if (produto.getGenero() != null) {
            response.setGeneroId(produto.getGenero().getId());
            response.setGeneroNome(produto.getGenero().getNome());
        }

        if (produto.getEspirito() != null) {
            response.setEspiritoId(produto.getEspirito().getId());
            response.setEspiritoNome(produto.getEspirito().getNome());
        }

        if (produto.getAutor() != null) {
            response.setAutorId(produto.getAutor().getId());
            response.setAutorNome(produto.getAutor().getNome());
        }

        return response;
    }
}
