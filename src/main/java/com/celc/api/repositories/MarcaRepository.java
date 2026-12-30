package com.celc.api.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.Marca;

public interface MarcaRepository extends JpaRepository<Marca, Long> {
    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
