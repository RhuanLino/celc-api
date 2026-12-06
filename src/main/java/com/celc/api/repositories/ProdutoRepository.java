package com.celc.api.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    boolean existsByCodigoBarras(Long codigoBarras);

    boolean existsByIsbn(Long isbn);

    boolean existsByCodigoBarrasAndIdNot(Long codigoBarras, Long id);

    boolean existsByIsbnAndIdNot(Long isbn, Long id);

    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByMarcaId(Long marcaId);

    boolean existsByGeneroId(Long generoId);

    boolean existsByEspiritoId(Long espiritoId);

    boolean existsByAutorId(Long autorId);
}
