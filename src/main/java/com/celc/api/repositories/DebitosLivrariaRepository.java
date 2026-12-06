package com.celc.api.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.DebitosLivraria;

public interface DebitosLivrariaRepository extends JpaRepository<DebitosLivraria, Long> {
    Optional<DebitosLivraria> findByVendaId(Long vendaId);
}
