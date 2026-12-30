package com.celc.api.models;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(
    name = "produtos",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_produtos_codigo_barras", columnNames = "codigo_barras"),
        @UniqueConstraint(name = "uk_produtos_isbn", columnNames = "isbn")
    }
)
public class Produto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_barras", nullable = false)
    private Long codigoBarras;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "descricao")
    private String descricao;

    @Column(name = "preco", precision = 10, scale = 2, nullable = false)
    private BigDecimal preco;

    @Column(name = "estoque", nullable = false)
    private Integer estoque;

    @Column(name = "validade")
    private LocalDate validade;

    @Column(name = "isbn")
    private Long isbn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "categoria_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_produtos_categorias")
    )
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "marca_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_produtos_marca")
    )
    private Marca marca;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "genero_id",
        foreignKey = @ForeignKey(name = "fk_produtos_genero")
    )
    private Genero genero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "espirito_id",
        foreignKey = @ForeignKey(name = "fk_produtos_espirito")
    )
    private Espirito espirito;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "autor_id",
        foreignKey = @ForeignKey(name = "fk_produtos_autor")
    )
    private Autor autor;

    public Long getId() {
        return id;
    }

    public Long getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(Long codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }

    public Long getIsbn() {
        return isbn;
    }

    public void setIsbn(Long isbn) {
        this.isbn = isbn;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public Espirito getEspirito() {
        return espirito;
    }

    public void setEspirito(Espirito espirito) {
        this.espirito = espirito;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }
}
