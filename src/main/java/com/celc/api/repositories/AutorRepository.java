package com.celc.api.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.Autor;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
