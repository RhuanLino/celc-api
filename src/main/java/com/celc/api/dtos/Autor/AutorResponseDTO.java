package com.celc.api.dtos.Autor;

public class AutorResponseDTO {
    private Long id;
    private String nome;

    public AutorResponseDTO() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
