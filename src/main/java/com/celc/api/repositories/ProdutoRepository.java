package com.celc.api.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.celc.api.models.Produto;

import jakarta.persistence.LockModeType;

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

    Optional<Produto> findByCodigoBarras(Long codigoBarras);

    /** Busca com lock de escrita para baixar/estornar estoque sem condição de corrida entre caixas. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> findByIdParaAtualizar(@Param("id") Long id);
}
