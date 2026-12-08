package com.celc.api.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Debito.DebitoResponseDTO;
import com.celc.api.dtos.Debito.PagamentoDebitoRequestDTO;
import com.celc.api.dtos.Debito.PagamentoDebitoResponseDTO;
import com.celc.api.models.Caixa;
import com.celc.api.models.DebitoPagamento;
import com.celc.api.models.DebitosLivraria;
import com.celc.api.models.Usuario;
import com.celc.api.models.types.FormaPagamento;
import com.celc.api.models.types.StatusDebito;
import com.celc.api.repositories.DebitoPagamentoRepository;
import com.celc.api.repositories.DebitosLivrariaRepository;

@Service
public class DebitoService {

    @Autowired
    private DebitosLivrariaRepository debitosRepository;

    @Autowired
    private DebitoPagamentoRepository pagamentoRepository;

    @Autowired
    private CaixaService caixaService;

    @Autowired
    private UsuarioLogadoService usuarioLogadoService;

    @Transactional(readOnly = true)
    public List<DebitoResponseDTO> listar(Long compradorId, StatusDebito status) {
        return debitosRepository.buscar(compradorId, status)
                .stream()
                .map(debito -> toResponseDTO(debito, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public DebitoResponseDTO buscarPorId(Long id) {
        DebitosLivraria debito = debitosRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Débito não encontrado"));
        return toResponseDTO(debito, pagamentoRepository.findByDebitoIdOrderByCriadoEmAsc(id));
    }

    /**
     * Registra um recebimento do débito no caixa aberto do operador logado.
     * Atualiza valorPago e o status: PARCIAL enquanto houver saldo, PAGO quando quitado.
     */
    @Transactional
    public DebitoResponseDTO receber(Long id, PagamentoDebitoRequestDTO dto) {
        if (dto == null || dto.formaPagamento() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Forma de pagamento é obrigatória");
        }
        if (dto.formaPagamento() == FormaPagamento.A_PRAZO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Débito não pode ser quitado a prazo");
        }
        if (dto.valor() == null || dto.valor().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor do pagamento deve ser maior que zero");
        }

        Usuario operador = usuarioLogadoService.obter();
        Caixa caixa = caixaService.caixaAbertoDo(operador);

        DebitosLivraria debito = debitosRepository.findByIdParaAtualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Débito não encontrado"));

        if (debito.getStatus() == StatusDebito.PAGO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Débito já está quitado");
        }

        BigDecimal valor = dto.valor().setScale(2, RoundingMode.HALF_UP);
        BigDecimal saldo = saldo(debito);
        if (valor.compareTo(saldo) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Valor maior que o saldo do débito (" + saldo + ")");
        }

        DebitoPagamento pagamento = new DebitoPagamento();
        pagamento.setDebito(debito);
        pagamento.setCaixa(caixa);
        pagamento.setOperador(operador);
        pagamento.setFormaPagamento(dto.formaPagamento());
        pagamento.setValor(valor);
        pagamento.setObservacao(dto.observacao() == null || dto.observacao().isBlank() ? null : dto.observacao().trim());
        pagamentoRepository.save(pagamento);

        debito.setValorPago(debito.getValorPago().add(valor));
        if (saldo(debito).signum() == 0) {
            debito.setStatus(StatusDebito.PAGO);
            debito.setDataPagamento(LocalDateTime.now());
        } else {
            debito.setStatus(StatusDebito.PARCIAL);
        }
        debito = debitosRepository.save(debito);

        return toResponseDTO(debito, pagamentoRepository.findByDebitoIdOrderByCriadoEmAsc(debito.getId()));
    }

    private static BigDecimal saldo(DebitosLivraria debito) {
        return debito.getValorTotal().subtract(debito.getValorPago());
    }

    static PagamentoDebitoResponseDTO toPagamentoDTO(DebitoPagamento p) {
        return new PagamentoDebitoResponseDTO(
                p.getId(),
                p.getDebito().getId(),
                p.getCaixa().getId(),
                p.getOperador().getId(),
                p.getOperador().getNome(),
                p.getFormaPagamento(),
                p.getValor(),
                p.getObservacao(),
                p.getCriadoEm());
    }

    private DebitoResponseDTO toResponseDTO(DebitosLivraria debito, List<DebitoPagamento> pagamentos) {
        return new DebitoResponseDTO(
                debito.getId(),
                debito.getVenda().getId(),
                debito.getComprador().getId(),
                debito.getComprador().getNome(),
                debito.getVendedor().getId(),
                debito.getVendedor().getNome(),
                debito.getValorTotal(),
                debito.getValorPago(),
                saldo(debito),
                debito.getStatus(),
                debito.getDataPagamento(),
                debito.getObservacao(),
                debito.getCriadoEm(),
                pagamentos == null ? null : pagamentos.stream().map(DebitoService::toPagamentoDTO).toList());
    }
}
