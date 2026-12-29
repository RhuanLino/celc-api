package com.celc.api.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.celc.api.security.SecurityConfig;
import com.celc.api.services.FormularioService;
import com.celc.api.services.JwtUtil;
import com.celc.api.services.LimiteEnvios;

@WebMvcTest(FormularioController.class)
@Import(SecurityConfig.class)
class FormularioControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private FormularioService formularioService;

    @MockitoBean
    private LimiteEnvios limiteEnvios;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    void formulariosSaoPublicosEUsamOIpDoVisitante() throws Exception {
        mvc.perform(post("/contatos").contentType(MediaType.APPLICATION_JSON).content("{}")
                .header("X-Forwarded-For", "1.1.1.1, 2.2.2.2")).andExpect(status().isNoContent());
        verify(limiteEnvios).registrar("2.2.2.2");

        mvc.perform(post("/pedidos-prece").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNoContent());
        verify(formularioService).enviarPedidoPrece(any());
    }

    @Test
    void oRestoContinuaExigindoLogin() throws Exception {
        mvc.perform(get("/contatos")).andExpect(status().isUnauthorized());
        mvc.perform(post("/produtos")).andExpect(status().isUnauthorized());
    }
}
