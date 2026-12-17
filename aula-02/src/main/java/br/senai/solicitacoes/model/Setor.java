package br.senai.solicitacoes.model;

public class Setor {
    private final int id;
    private final String nome;

    public Setor(String nome) { this(0, nome); }

    public Setor(int id, String nome) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Nome do setor é obrigatório.");
        this.id = id;
        this.nome = nome.trim();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
}
