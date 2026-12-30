package com.celc.api.dtos.Debito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.celc.api.models.types.StatusDebito;

/** pagamentos vem nulo na listagem para evitar consultas por item. */
public record DebitoResponseDTO(
        Long id,
        Long vendaId,
        Long compradorId,
        String compradorNome,
        Long vendedorId,
        String vendedorNome,
        BigDecimal valorTotal,
        BigDecimal valorPago,
        BigDecimal saldo,
        StatusDebito status,
        LocalDateTime dataPagamento,
        String observacao,
        LocalDateTime criadoEm,
        List<PagamentoDebitoResponseDTO> pagamentos) {}
