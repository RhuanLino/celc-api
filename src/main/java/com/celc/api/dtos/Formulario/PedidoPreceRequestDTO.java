package com.celc.api.dtos.Formulario;

public record PedidoPreceRequestDTO(
        String nome,
        String problema,
        String endereco,
        String cidade,
        String uf,
        String email,
        String whatsapp,
        boolean consentimento) {}
