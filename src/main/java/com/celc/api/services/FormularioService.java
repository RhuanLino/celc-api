package com.celc.api.services;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Formulario.ContatoRequestDTO;
import com.celc.api.dtos.Formulario.PedidoPreceRequestDTO;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;

/**
 * Repassa os formulários do site para o e-mail da casa. Nada é gravado no banco nem no log:
 * o pedido de preces pode trazer dados de saúde e de religião, sensíveis pela LGPD.
 */
@Service
public class FormularioService {

    private static final Logger log = LoggerFactory.getLogger(FormularioService.class);
    private static final ZoneId BRASILIA = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final JavaMailSender mailSender;
    private final String remetente;
    private final String destino;

    public FormularioService(JavaMailSender mailSender,
                             @Value("${spring.mail.username}") String remetente,
                             @Value("${formularios.destino}") String destino) {
        this.mailSender = mailSender;
        this.remetente = remetente;
        this.destino = destino;
    }

    public void enviarContato(ContatoRequestDTO dto) {
        String email = email(obrigatorio(linha(dto.email(), 254, "E-mail"), "E-mail"));
        String corpo = campo("Nome", obrigatorio(linha(dto.nome(), 120, "Nome"), "Nome"))
                + campo("E-mail", email)
                + "\nMensagem:\n" + obrigatorio(texto(dto.mensagem(), 3000, "Mensagem"), "Mensagem") + "\n";

        enviar("Contato pelo site", corpo, email, agora());
    }

    public void enviarPedidoPrece(PedidoPreceRequestDTO dto) {
        if (!dto.consentimento()) throw invalido("O consentimento é obrigatório");

        String agora = agora();
        String email = email(linha(dto.email(), 254, "E-mail"));
        String corpo = campo("Nome", obrigatorio(linha(dto.nome(), 120, "Nome"), "Nome"))
                + campo("Endereço", linha(dto.endereco(), 200, "Endereço"))
                + campo("Cidade", linha(dto.cidade(), 100, "Cidade"))
                + campo("Estado", linha(dto.uf(), 2, "Estado"))
                + campo("E-mail", email)
                + campo("WhatsApp", linha(dto.whatsapp(), 20, "WhatsApp"))
                + "\nMotivo do pedido:\n" + obrigatorio(texto(dto.problema(), 3000, "Motivo"), "Motivo") + "\n"
                + "\n--\nA pessoa autorizou o uso destes dados para o trabalho de preces em " + agora + "."
                + "\nConteúdo reservado: não encaminhe para fora da equipe responsável.\n";

        enviar("Pedido de preces pelo site", corpo, email, agora);
    }

    /** O assunto leva só a data, que também impede o Gmail de juntar envios de pessoas diferentes. */
    private void enviar(String assunto, String corpo, String responderPara, String agora) {
        if (remetente.isBlank()) {
            log.error("Formulário não enviado: defina MAIL_USERNAME e MAIL_PASSWORD");
            throw indisponivel();
        }

        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom(remetente);
        mensagem.setTo(destino);
        mensagem.setSubject(assunto + " - " + agora);
        mensagem.setText(corpo);
        if (!responderPara.isEmpty()) mensagem.setReplyTo(responderPara);

        try {
            mailSender.send(mensagem);
        } catch (MailException e) {
            log.error("Formulário não enviado: {}", e.getMessage());
            throw indisponivel();
        }
    }

    private static String agora() {
        return ZonedDateTime.now(BRASILIA).format(DATA_HORA);
    }

    private static String campo(String nome, String valor) {
        return valor.isEmpty() ? "" : nome + ": " + valor + "\n";
    }

    private static String texto(String valor, int maximo, String nome) {
        String limpo = valor == null ? "" : valor.strip();
        if (limpo.length() > maximo) throw invalido(nome + " tem mais de " + maximo + " caracteres");
        return limpo;
    }

    /** Sem quebras de linha, para um campo não se passar por outro no e-mail. */
    private static String linha(String valor, int maximo, String nome) {
        return texto(valor, maximo, nome).replaceAll("[\\s\\p{Cntrl}]+", " ");
    }

    private static String obrigatorio(String valor, String nome) {
        if (valor.isEmpty()) throw invalido(nome + " é obrigatório");
        return valor;
    }

    private static String email(String valor) {
        if (valor.isEmpty()) return valor;
        try {
            if (!valor.matches("[^\\s@<>(),;:\"]+@[^\\s@<>(),;:\"]+\\.[^\\s@<>(),;:\"]+")) throw new AddressException();
            new InternetAddress(valor, true);
            return valor;
        } catch (AddressException e) {
            throw invalido("E-mail inválido");
        }
    }

    private static ResponseStatusException invalido(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    private static ResponseStatusException indisponivel() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Não foi possível enviar agora");
    }
}
