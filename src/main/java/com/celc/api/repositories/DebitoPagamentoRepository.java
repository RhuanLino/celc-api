package com.celc.api.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.celc.api.models.DebitoPagamento;

public interface DebitoPagamentoRepository extends JpaRepository<DebitoPagamento, Long> {
    List<DebitoPagamento> findByDebitoIdOrderByCriadoEmAsc(Long debitoId);

    List<DebitoPagamento> findByCaixaIdOrderByCriadoEmAsc(Long caixaId);
}
