package com.celc.api.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.CaixaMovimento;

public interface CaixaMovimentoRepository extends JpaRepository<CaixaMovimento, Long> {
    List<CaixaMovimento> findByCaixaIdOrderByCriadoEmAsc(Long caixaId);
}
