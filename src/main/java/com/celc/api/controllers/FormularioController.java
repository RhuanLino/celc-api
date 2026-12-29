package com.celc.api.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.celc.api.dtos.Formulario.ContatoRequestDTO;
import com.celc.api.dtos.Formulario.PedidoPreceRequestDTO;
import com.celc.api.services.FormularioService;
import com.celc.api.services.LimiteEnvios;

import jakarta.servlet.http.HttpServletRequest;

/** Formulários públicos do site: os únicos POST sem login além de /auth. */
@RestController
public class FormularioController {

    private final FormularioService formularioService;
    private final LimiteEnvios limiteEnvios;

    public FormularioController(FormularioService formularioService, LimiteEnvios limiteEnvios) {
        this.formularioService = formularioService;
        this.limiteEnvios = limiteEnvios;
    }

    @PostMapping("/contatos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void contato(@RequestBody ContatoRequestDTO dto, HttpServletRequest request,
                        @RequestHeader(name = "X-Forwarded-For", required = false) String encaminhado) {
        limiteEnvios.registrar(origem(request, encaminhado));
        formularioService.enviarContato(dto);
    }

    @PostMapping("/pedidos-prece")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pedidoPrece(@RequestBody PedidoPreceRequestDTO dto, HttpServletRequest request,
                            @RequestHeader(name = "X-Forwarded-For", required = false) String encaminhado) {
        limiteEnvios.registrar(origem(request, encaminhado));
        formularioService.enviarPedidoPrece(dto);
    }

    /**
     * O site chama a API pelo servidor e repassa o IP do visitante. Vale o último da lista,
     * que é o acrescentado pelo servidor mais próximo. Como o cabeçalho pode ser forjado,
     * LimiteEnvios também tem um teto geral.
     */
    private String origem(HttpServletRequest request, String encaminhado) {
        if (encaminhado == null || encaminhado.isBlank()) return request.getRemoteAddr();
        return encaminhado.substring(encaminhado.lastIndexOf(',') + 1).trim();
    }
}
