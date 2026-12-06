package com.celc.api.dtos.Venda;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.celc.api.models.types.StatusVenda;

public record VendaResponseDTO(
        Long id,
        Long caixaId,
        Long operadorId,
        String operadorNome,
        Long compradorId,
        String compradorNome,
        LocalDateTime dataVenda,
        StatusVenda status,
        BigDecimal subtotal,
        BigDecimal desconto,
        BigDecimal total,
        BigDecimal troco,
        String observacao,
        List<ItemVendaResponseDTO> itens,
        List<PagamentoResponseDTO> pagamentos) {}
