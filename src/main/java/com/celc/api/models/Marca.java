package com.celc.api.models;

import jakarta.persistence.*;

@Entity
@Table(
    name = "marcas",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_marcas_nome", columnNames = "nome")
    }
)
public class Marca {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;
    
    @Column(name = "ramo")
    private String ramo;

    @Column(name = "cnpj")
    private Long cnpj;

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRamo() {
        return ramo;
    }

    public void setRamo(String ramo) {
        this.ramo = ramo;
    }

    public Long getCnpj() {
        return cnpj;
    }

    public void setCnpj(Long cnpj) {
        this.cnpj = cnpj;
    }
}
