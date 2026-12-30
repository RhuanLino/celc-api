package com.celc.api.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.celc.api.models.DebitosLivraria;
import com.celc.api.models.types.StatusDebito;

import jakarta.persistence.LockModeType;

public interface DebitosLivrariaRepository extends JpaRepository<DebitosLivraria, Long> {
    Optional<DebitosLivraria> findByVendaId(Long vendaId);

    /** Filtros opcionais: nulo em compradorId ou status ignora o filtro. */
    @Query("""
            select d from DebitosLivraria d
            where (:compradorId is null or d.comprador.id = :compradorId)
              and (:status is null or d.status = :status)
            order by d.criadoEm desc
            """)
    List<DebitosLivraria> buscar(@Param("compradorId") Long compradorId, @Param("status") StatusDebito status);

    /** Lock de escrita para que dois recebimentos simultâneos não paguem além do saldo. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DebitosLivraria d where d.id = :id")
    Optional<DebitosLivraria> findByIdParaAtualizar(@Param("id") Long id);
}
