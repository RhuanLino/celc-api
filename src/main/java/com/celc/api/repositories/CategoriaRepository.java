package com.celc.api.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
