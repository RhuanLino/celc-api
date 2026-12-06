package com.celc.api.dtos.Venda;

/** Informe produtoId ou codigoBarras (leitura do scanner). */
public record ItemVendaRequestDTO(Long produtoId, Long codigoBarras, Integer quantidade) {}
