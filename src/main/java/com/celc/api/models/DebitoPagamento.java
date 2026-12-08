package com.celc.api.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.celc.api.models.types.FormaPagamento;

import jakarta.persistence.*;

/** Recebimento (total ou parcial) de um débito a prazo, registrado no caixa de quem recebeu. */
@Entity
@Table(name = "debito_pagamentos")
public class DebitoPagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "debito_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_debito_pagamentos_debito")
    )
    private DebitosLivraria debito;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "caixa_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_debito_pagamentos_caixa")
    )
    private Caixa caixa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "operador_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_debito_pagamentos_operador")
    )
    private Usuario operador;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false)
    private FormaPagamento formaPagamento;

    @Column(name = "valor", precision = 10, scale = 2, nullable = false)
    private BigDecimal valor;

    @Column(name = "observacao")
    private String observacao;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    public Long getId() {
        return id;
    }

    public DebitosLivraria getDebito() {
        return debito;
    }

    public void setDebito(DebitosLivraria debito) {
        this.debito = debito;
    }

    public Caixa getCaixa() {
        return caixa;
    }

    public void setCaixa(Caixa caixa) {
        this.caixa = caixa;
    }

    public Usuario getOperador() {
        return operador;
    }

    public void setOperador(Usuario operador) {
        this.operador = operador;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
