package br.senai.solicitacoes.model;

public class Solicitante {
    private final int id;
    private final String nome;
    private final String setor;

    public Solicitante(String nome, String setor) { this(0, nome, setor); }

    public Solicitante(int id, String nome, String setor) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Nome do solicitante é obrigatório.");
        if (setor == null || setor.isBlank()) throw new IllegalArgumentException("Setor de origem é obrigatório.");
        this.id = id;
        this.nome = nome.trim();
        this.setor = setor.trim();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getSetor() { return setor; }
}
