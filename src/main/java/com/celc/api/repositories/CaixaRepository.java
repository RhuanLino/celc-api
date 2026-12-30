package com.celc.api.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.Caixa;
import com.celc.api.models.types.StatusCaixa;

public interface CaixaRepository extends JpaRepository<Caixa, Long> {
    Optional<Caixa> findByOperadorIdAndStatus(Long operadorId, StatusCaixa status);

    boolean existsByOperadorIdAndStatus(Long operadorId, StatusCaixa status);

    List<Caixa> findAllByOrderByAbertoEmDesc();
}
