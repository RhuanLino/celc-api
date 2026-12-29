package com.celc.api.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Formulario.ContatoRequestDTO;
import com.celc.api.dtos.Formulario.PedidoPreceRequestDTO;

class FormularioServiceTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final FormularioService service = new FormularioService(mailSender, "site@exemplo.com", "casa@exemplo.com");

    private SimpleMailMessage enviada() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        return captor.getValue();
    }

    private static void assertStatus(int status, Executable acao) {
        assertEquals(status, assertThrows(ResponseStatusException.class, acao).getStatusCode().value());
    }

    @Test
    void contatoVaiParaACasaERespondeParaAPessoa() {
        service.enviarContato(new ContatoRequestDTO(" Ana\nE-mail: falso@x.com ", "ana@exemplo.com", "Olá\nTudo bem?"));

        SimpleMailMessage mensagem = enviada();
        assertEquals("casa@exemplo.com", mensagem.getTo()[0]);
        assertEquals("site@exemplo.com", mensagem.getFrom());
        assertEquals("ana@exemplo.com", mensagem.getReplyTo());
        assertFalse(mensagem.getSubject().contains("Ana"));
        assertTrue(mensagem.getText().startsWith("Nome: Ana E-mail: falso@x.com\nE-mail: ana@exemplo.com\n"));
        assertTrue(mensagem.getText().contains("Olá\nTudo bem?"));
    }

    @Test
    void pedidoDePreceAceitaSoOsCamposObrigatorios() {
        service.enviarPedidoPrece(new PedidoPreceRequestDTO("Ana", "Saúde", null, "", null, null, null, true));

        SimpleMailMessage mensagem = enviada();
        assertNull(mensagem.getReplyTo());
        assertTrue(mensagem.getText().contains("Motivo do pedido:\nSaúde"));
        assertFalse(mensagem.getText().contains("Endereço"));
    }

    @Test
    void recusaDadosInvalidosSemEnviar() {
        assertStatus(400, () -> service.enviarPedidoPrece(new PedidoPreceRequestDTO("Ana", "Saúde", null, null, null, null, null, false)));
        assertStatus(400, () -> service.enviarPedidoPrece(new PedidoPreceRequestDTO("Ana", " ", null, null, null, null, null, true)));
        assertStatus(400, () -> service.enviarContato(new ContatoRequestDTO("", "ana@exemplo.com", "Oi")));
        assertStatus(400, () -> service.enviarContato(new ContatoRequestDTO("Ana", "ana@exemplo.com", "x".repeat(3001))));
        for (String email : new String[] { "", "ana", "ana@exemplo", "ana@x.com,b@x.com", "a..b@x.com", "ana@x.com\nBcc: b@x.com" }) {
            assertStatus(400, () -> service.enviarContato(new ContatoRequestDTO("Ana", email, "Oi")));
        }
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void falhaDeEnvioNaoPassaPorSucesso() {
        ContatoRequestDTO dto = new ContatoRequestDTO("Ana", "ana@exemplo.com", "Oi");
        assertStatus(503, () -> new FormularioService(mailSender, "", "casa@exemplo.com").enviarContato(dto));

        doThrow(new MailSendException("fora do ar")).when(mailSender).send(any(SimpleMailMessage.class));
        assertStatus(503, () -> service.enviarContato(dto));
    }
}
