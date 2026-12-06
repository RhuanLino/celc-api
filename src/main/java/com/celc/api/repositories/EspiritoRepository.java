package com.celc.api.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.Espirito;

public interface EspiritoRepository extends JpaRepository<Espirito, Long> {
    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
