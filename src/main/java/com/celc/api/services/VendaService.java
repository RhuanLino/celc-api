package com.celc.api.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.celc.api.dtos.Venda.CancelarVendaRequestDTO;
import com.celc.api.dtos.Venda.ItemVendaRequestDTO;
import com.celc.api.dtos.Venda.ItemVendaResponseDTO;
import com.celc.api.dtos.Venda.PagamentoRequestDTO;
import com.celc.api.dtos.Venda.PagamentoResponseDTO;
import com.celc.api.dtos.Venda.VendaRequestDTO;
import com.celc.api.dtos.Venda.VendaResponseDTO;
import com.celc.api.models.Caixa;
import com.celc.api.models.DebitosLivraria;
import com.celc.api.models.Produto;
import com.celc.api.models.Usuario;
import com.celc.api.models.Venda;
import com.celc.api.models.VendaItem;
import com.celc.api.models.VendaPagamento;
import com.celc.api.models.types.FormaPagamento;
import com.celc.api.models.types.StatusCaixa;
import com.celc.api.models.types.StatusDebito;
import com.celc.api.models.types.StatusVenda;
import com.celc.api.repositories.DebitosLivrariaRepository;
import com.celc.api.repositories.ProdutoRepository;
import com.celc.api.repositories.UsuarioRepository;
import com.celc.api.repositories.VendaRepository;

@Service
public class VendaService {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private DebitosLivrariaRepository debitosRepository;

    @Autowired
    private CaixaService caixaService;

    @Autowired
    private UsuarioLogadoService usuarioLogadoService;

    @Transactional(readOnly = true)
    public List<VendaResponseDTO> listar(Long caixaId) {
        List<Venda> vendas = caixaId == null
                ? vendaRepository.findAllByOrderByDataVendaDesc()
                : vendaRepository.findByCaixaIdOrderByDataVendaAsc(caixaId);
        return vendas.stream().map(this::toResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public VendaResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscar(id));
    }

    @Transactional
    public VendaResponseDTO criar(VendaRequestDTO dto) {
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Corpo da venda é obrigatório");
        }

        Usuario operador = usuarioLogadoService.obter();
        Caixa caixa = caixaService.caixaAbertoDo(operador);

        Venda venda = new Venda();
        venda.setCaixa(caixa);
        venda.setOperador(operador);
        venda.setStatus(StatusVenda.FINALIZADA);
        venda.setObservacao(dto.observacao());

        // 1. Itens: congela preço e baixa estoque
        if (dto.itens() == null || dto.itens().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A venda precisa ter ao menos um item");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemVendaRequestDTO itemDto : dto.itens()) {
            VendaItem item = montarItem(itemDto);
            venda.adicionarItem(item);
            subtotal = subtotal.add(item.getSubtotal());
        }

        // 2. Desconto e total
        BigDecimal desconto = dto.desconto() == null ? BigDecimal.ZERO : dinheiro(dto.desconto());
        if (desconto.signum() < 0 || desconto.compareTo(subtotal) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Desconto inválido");
        }
        BigDecimal total = subtotal.subtract(desconto);
        venda.setDesconto(desconto);
        venda.setTotal(total);

        // 3. Pagamentos (pode haver mais de um) e troco
        if (dto.pagamentos() == null || dto.pagamentos().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe ao menos uma forma de pagamento");
        }

        BigDecimal totalPago = BigDecimal.ZERO;
        BigDecimal pagoEmDinheiro = BigDecimal.ZERO;
        BigDecimal pagoAPrazo = BigDecimal.ZERO;

        for (PagamentoRequestDTO pagDto : dto.pagamentos()) {
            if (pagDto.formaPagamento() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Forma de pagamento é obrigatória");
            }
            if (pagDto.valor() == null || pagDto.valor().signum() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor do pagamento deve ser maior que zero");
            }

            BigDecimal valor = dinheiro(pagDto.valor());
            VendaPagamento pagamento = new VendaPagamento();
            pagamento.setFormaPagamento(pagDto.formaPagamento());
            pagamento.setValor(valor);
            venda.adicionarPagamento(pagamento);

            totalPago = totalPago.add(valor);
            if (pagDto.formaPagamento() == FormaPagamento.DINHEIRO) {
                pagoEmDinheiro = pagoEmDinheiro.add(valor);
            } else if (pagDto.formaPagamento() == FormaPagamento.A_PRAZO) {
                pagoAPrazo = pagoAPrazo.add(valor);
            }
        }

        if (totalPago.compareTo(total) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Pagamento insuficiente: total " + total + ", pago " + totalPago);
        }

        BigDecimal troco = totalPago.subtract(total);
        if (troco.compareTo(pagoEmDinheiro) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Troco só pode sair de pagamento em dinheiro; valores em outras formas excedem o total");
        }
        venda.setTroco(troco);

        // 4. Comprador (obrigatório no fiado)
        if (dto.compradorId() != null) {
            Usuario comprador = usuarioRepository.findById(dto.compradorId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comprador não encontrado"));
            venda.setComprador(comprador);
        }
        if (pagoAPrazo.signum() > 0 && venda.getComprador() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Venda a prazo exige comprador identificado");
        }

        venda = vendaRepository.save(venda);

        // 5. Fiado vira débito da livraria
        if (pagoAPrazo.signum() > 0) {
            DebitosLivraria debito = new DebitosLivraria();
            debito.setVenda(venda);
            debito.setComprador(venda.getComprador());
            debito.setVendedor(operador);
            debito.setValorTotal(pagoAPrazo);
            debito.setValorPago(BigDecimal.ZERO);
            debito.setStatus(StatusDebito.PENDENTE);
            debitosRepository.save(debito);
        }

        return toResponseDTO(venda);
    }

    @Transactional
    public VendaResponseDTO cancelar(Long id, CancelarVendaRequestDTO dto) {
        Venda venda = buscar(id);

        if (venda.getStatus() == StatusVenda.CANCELADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Venda já está cancelada");
        }
        if (venda.getCaixa().getStatus() != StatusCaixa.ABERTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é possível cancelar venda de caixa já fechado");
        }

        debitosRepository.findByVendaId(venda.getId()).ifPresent(debito -> {
            if (debito.getValorPago().signum() > 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Venda possui débito a prazo com pagamentos registrados");
            }
            debitosRepository.delete(debito);
        });

        // Estorna estoque
        for (VendaItem item : venda.getItens()) {
            Produto produto = produtoRepository.findByIdParaAtualizar(item.getProduto().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
            produto.setEstoque(produto.getEstoque() + item.getQuantidade());
        }

        venda.setStatus(StatusVenda.CANCELADA);
        String motivo = dto == null || dto.motivo() == null || dto.motivo().isBlank() ? null : dto.motivo().trim();
        if (motivo != null) {
            String obs = venda.getObservacao() == null ? "" : venda.getObservacao() + " | ";
            venda.setObservacao(truncar(obs + "Cancelada: " + motivo));
        }

        return toResponseDTO(vendaRepository.save(venda));
    }

    private VendaItem montarItem(ItemVendaRequestDTO dto) {
        if (dto == null || dto.quantidade() == null || dto.quantidade() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantidade do item deve ser maior que zero");
        }

        Long produtoId = dto.produtoId();
        if (produtoId == null) {
            if (dto.codigoBarras() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe produtoId ou codigoBarras do item");
            }
            produtoId = produtoRepository.findByCodigoBarras(dto.codigoBarras())
                    .map(Produto::getId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Produto com código de barras " + dto.codigoBarras() + " não encontrado"));
        }

        Produto produto = produtoRepository.findByIdParaAtualizar(produtoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto não encontrado"));

        if (produto.getValidade() != null && produto.getValidade().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto vencido: " + produto.getNome());
        }
        if (produto.getEstoque() < dto.quantidade()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Estoque insuficiente para " + produto.getNome() + " (disponível: " + produto.getEstoque() + ")");
        }

        produto.setEstoque(produto.getEstoque() - dto.quantidade());

        VendaItem item = new VendaItem();
        item.setProduto(produto);
        item.setQuantidade(dto.quantidade());
        item.setPrecoUnitario(produto.getPreco());
        item.setSubtotal(dinheiro(produto.getPreco().multiply(BigDecimal.valueOf(dto.quantidade()))));
        return item;
    }

    private Venda buscar(Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venda não encontrada"));
    }

    private static BigDecimal dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private static String truncar(String texto) {
        return texto.length() > 255 ? texto.substring(0, 255) : texto;
    }

    private VendaResponseDTO toResponseDTO(Venda venda) {
        List<ItemVendaResponseDTO> itens = venda.getItens().stream()
                .map(i -> new ItemVendaResponseDTO(
                        i.getId(),
                        i.getProduto().getId(),
                        i.getProduto().getNome(),
                        i.getQuantidade(),
                        i.getPrecoUnitario(),
                        i.getSubtotal()))
                .toList();

        List<PagamentoResponseDTO> pagamentos = venda.getPagamentos().stream()
                .map(p -> new PagamentoResponseDTO(p.getId(), p.getFormaPagamento(), p.getValor()))
                .toList();

        Usuario comprador = venda.getComprador();

        return new VendaResponseDTO(
                venda.getId(),
                venda.getCaixa().getId(),
                venda.getOperador().getId(),
                venda.getOperador().getNome(),
                comprador == null ? null : comprador.getId(),
                comprador == null ? null : comprador.getNome(),
                venda.getDataVenda(),
                venda.getStatus(),
                venda.getTotal().add(venda.getDesconto()),
                venda.getDesconto(),
                venda.getTotal(),
                venda.getTroco(),
                venda.getObservacao(),
                itens,
                pagamentos);
    }
}
