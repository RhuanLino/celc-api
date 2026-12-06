package com.celc.api.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.Venda;

public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByCaixaIdOrderByDataVendaAsc(Long caixaId);

    List<Venda> findAllByOrderByDataVendaDesc();
}
