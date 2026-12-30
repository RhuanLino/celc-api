package com.celc.api.dtos.Venda;

import java.math.BigDecimal;
import java.util.List;

public record VendaRequestDTO(
        List<ItemVendaRequestDTO> itens,
        List<PagamentoRequestDTO> pagamentos,
        BigDecimal desconto,
        Long compradorId,
        String observacao) {}
