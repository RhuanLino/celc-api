package com.celc.api.dtos.Genero;

public class GeneroResponseDTO {
    private Long id;
    private String nome;

    public GeneroResponseDTO() {}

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
