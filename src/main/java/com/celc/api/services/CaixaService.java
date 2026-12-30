package com.celc.api.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Caixa.AbrirCaixaRequestDTO;
import com.celc.api.dtos.Caixa.CaixaResponseDTO;
import com.celc.api.dtos.Caixa.FecharCaixaRequestDTO;
import com.celc.api.dtos.Caixa.MovimentoCaixaRequestDTO;
import com.celc.api.dtos.Caixa.MovimentoCaixaResponseDTO;
import com.celc.api.dtos.Caixa.ResumoCaixaDTO;
import com.celc.api.models.Caixa;
import com.celc.api.models.CaixaMovimento;
import com.celc.api.models.DebitoPagamento;
import com.celc.api.models.Usuario;
import com.celc.api.models.Venda;
import com.celc.api.models.VendaPagamento;
import com.celc.api.models.types.FormaPagamento;
import com.celc.api.models.types.StatusCaixa;
import com.celc.api.models.types.StatusVenda;
import com.celc.api.models.types.TipoMovimentoCaixa;
import com.celc.api.repositories.CaixaMovimentoRepository;
import com.celc.api.repositories.CaixaRepository;
import com.celc.api.repositories.DebitoPagamentoRepository;
import com.celc.api.repositories.VendaRepository;

@Service
public class CaixaService {

    @Autowired
    private CaixaRepository caixaRepository;

    @Autowired
    private CaixaMovimentoRepository movimentoRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private DebitoPagamentoRepository debitoPagamentoRepository;

    @Autowired
    private UsuarioLogadoService usuarioLogadoService;

    @Transactional(readOnly = true)
    public List<CaixaResponseDTO> listar() {
        return caixaRepository.findAllByOrderByAbertoEmDesc()
                .stream()
                .map(caixa -> toResponseDTO(caixa, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public CaixaResponseDTO buscarPorId(Long id) {
        Caixa caixa = buscar(id);
        return toResponseDTO(caixa, calcularResumo(caixa));
    }

    @Transactional(readOnly = true)
    public CaixaResponseDTO buscarAtual() {
        Caixa caixa = caixaAbertoDo(usuarioLogadoService.obter());
        return toResponseDTO(caixa, calcularResumo(caixa));
    }

    @Transactional
    public CaixaResponseDTO abrir(AbrirCaixaRequestDTO dto) {
        Usuario operador = usuarioLogadoService.obter();

        if (dto == null || dto.valorAbertura() == null || dto.valorAbertura().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor de abertura (fundo de troco) inválido");
        }

        if (caixaRepository.existsByOperadorIdAndStatus(operador.getId(), StatusCaixa.ABERTO)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Operador já possui um caixa aberto");
        }

        Caixa caixa = new Caixa();
        caixa.setOperador(operador);
        caixa.setStatus(StatusCaixa.ABERTO);
        caixa.setValorAbertura(dinheiro(dto.valorAbertura()));
        caixa.setAbertoEm(LocalDateTime.now());
        caixa.setObservacao(dto.observacao());

        caixa = caixaRepository.save(caixa);
        return toResponseDTO(caixa, calcularResumo(caixa));
    }

    @Transactional
    public MovimentoCaixaResponseDTO movimentar(Long caixaId, MovimentoCaixaRequestDTO dto) {
        Caixa caixa = buscar(caixaId);
        exigirAberto(caixa);

        if (dto == null || dto.tipo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo do movimento é obrigatório (SANGRIA ou SUPRIMENTO)");
        }
        if (dto.valor() == null || dto.valor().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor do movimento deve ser maior que zero");
        }

        BigDecimal valor = dinheiro(dto.valor());

        if (dto.tipo() == TipoMovimentoCaixa.SANGRIA) {
            BigDecimal disponivel = calcularResumo(caixa).dinheiroEsperado();
            if (valor.compareTo(disponivel) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Sangria maior que o dinheiro disponível no caixa (" + disponivel + ")");
            }
        }

        CaixaMovimento movimento = new CaixaMovimento();
        movimento.setCaixa(caixa);
        movimento.setTipo(dto.tipo());
        movimento.setValor(valor);
        movimento.setMotivo(dto.motivo());
        movimento.setUsuario(usuarioLogadoService.obter());

        return toMovimentoDTO(movimentoRepository.save(movimento));
    }

    @Transactional
    public CaixaResponseDTO fechar(Long caixaId, FecharCaixaRequestDTO dto) {
        Caixa caixa = buscar(caixaId);
        exigirAberto(caixa);

        if (dto == null || dto.valorContado() == null || dto.valorContado().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor contado em dinheiro é obrigatório");
        }

        ResumoCaixaDTO resumo = calcularResumo(caixa);
        BigDecimal contado = dinheiro(dto.valorContado());

        caixa.setStatus(StatusCaixa.FECHADO);
        caixa.setFechadoEm(LocalDateTime.now());
        caixa.setValorEsperado(resumo.dinheiroEsperado());
        caixa.setValorContado(contado);
        caixa.setDiferenca(contado.subtract(resumo.dinheiroEsperado()));
        if (dto.observacao() != null && !dto.observacao().isBlank()) {
            caixa.setObservacao(dto.observacao().trim());
        }

        return toResponseDTO(caixaRepository.save(caixa), resumo);
    }

    /** Usado pela VendaService dentro da transação dela: caixa ABERTO do operador ou 409. */
    public Caixa caixaAbertoDo(Usuario operador) {
        return caixaRepository.findByOperadorIdAndStatus(operador.getId(), StatusCaixa.ABERTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Operador não possui caixa aberto"));
    }

    private ResumoCaixaDTO calcularResumo(Caixa caixa) {
        List<Venda> vendas = caixa.getId() == null ? List.of() : vendaRepository.findByCaixaIdOrderByDataVendaAsc(caixa.getId());
        List<CaixaMovimento> movimentos = caixa.getId() == null ? List.of() : movimentoRepository.findByCaixaIdOrderByCriadoEmAsc(caixa.getId());

        Map<FormaPagamento, BigDecimal> porForma = new EnumMap<>(FormaPagamento.class);
        for (FormaPagamento forma : FormaPagamento.values()) {
            porForma.put(forma, BigDecimal.ZERO);
        }

        long finalizadas = 0;
        long canceladas = 0;
        BigDecimal totalVendido = BigDecimal.ZERO;
        BigDecimal troco = BigDecimal.ZERO;

        for (Venda venda : vendas) {
            if (venda.getStatus() == StatusVenda.CANCELADA) {
                canceladas++;
                continue;
            }
            finalizadas++;
            totalVendido = totalVendido.add(venda.getTotal());
            troco = troco.add(venda.getTroco());
            for (VendaPagamento pagamento : venda.getPagamentos()) {
                porForma.merge(pagamento.getFormaPagamento(), pagamento.getValor(), BigDecimal::add);
            }
        }

        List<DebitoPagamento> recebimentos = caixa.getId() == null ? List.of() : debitoPagamentoRepository.findByCaixaIdOrderByCriadoEmAsc(caixa.getId());
        Map<FormaPagamento, BigDecimal> recebidoPorForma = new EnumMap<>(FormaPagamento.class);
        for (FormaPagamento forma : FormaPagamento.values()) {
            recebidoPorForma.put(forma, BigDecimal.ZERO);
        }
        BigDecimal totalRecebido = BigDecimal.ZERO;
        for (DebitoPagamento recebimento : recebimentos) {
            recebidoPorForma.merge(recebimento.getFormaPagamento(), recebimento.getValor(), BigDecimal::add);
            totalRecebido = totalRecebido.add(recebimento.getValor());
        }

        BigDecimal suprimentos = somarMovimentos(movimentos, TipoMovimentoCaixa.SUPRIMENTO);
        BigDecimal sangrias = somarMovimentos(movimentos, TipoMovimentoCaixa.SANGRIA);

        BigDecimal dinheiroEsperado = caixa.getValorAbertura()
                .add(porForma.get(FormaPagamento.DINHEIRO))
                .subtract(troco)
                .add(recebidoPorForma.get(FormaPagamento.DINHEIRO))
                .add(suprimentos)
                .subtract(sangrias);

        return new ResumoCaixaDTO(
                finalizadas,
                canceladas,
                totalVendido,
                porForma,
                troco,
                totalRecebido,
                recebidoPorForma,
                suprimentos,
                sangrias,
                dinheiroEsperado,
                movimentos.stream().map(this::toMovimentoDTO).toList(),
                recebimentos.stream().map(DebitoService::toPagamentoDTO).toList());
    }

    private BigDecimal somarMovimentos(List<CaixaMovimento> movimentos, TipoMovimentoCaixa tipo) {
        return movimentos.stream()
                .filter(m -> m.getTipo() == tipo)
                .map(CaixaMovimento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void exigirAberto(Caixa caixa) {
        if (caixa.getStatus() != StatusCaixa.ABERTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Caixa já está fechado");
        }
    }

    private Caixa buscar(Long id) {
        return caixaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Caixa não encontrado"));
    }

    private static BigDecimal dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private MovimentoCaixaResponseDTO toMovimentoDTO(CaixaMovimento m) {
        return new MovimentoCaixaResponseDTO(
                m.getId(),
                m.getTipo(),
                m.getValor(),
                m.getMotivo(),
                m.getUsuario().getId(),
                m.getUsuario().getNome(),
                m.getCriadoEm());
    }

    private CaixaResponseDTO toResponseDTO(Caixa caixa, ResumoCaixaDTO resumo) {
        return new CaixaResponseDTO(
                caixa.getId(),
                caixa.getOperador().getId(),
                caixa.getOperador().getNome(),
                caixa.getStatus(),
                caixa.getValorAbertura(),
                caixa.getAbertoEm(),
                caixa.getFechadoEm(),
                caixa.getValorEsperado(),
                caixa.getValorContado(),
                caixa.getDiferenca(),
                caixa.getObservacao(),
                resumo);
    }
}
