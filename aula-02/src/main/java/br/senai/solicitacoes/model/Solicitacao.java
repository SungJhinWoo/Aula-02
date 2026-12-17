package br.senai.solicitacoes.model;

public class Solicitacao {
    private final int id;
    private final String descricao;
    private StatusSolicitacao status;
    private final Solicitante solicitante;
    private final Setor setor;

    public Solicitacao(String descricao, Solicitante solicitante, Setor setor) {
        this(0, descricao, solicitante, setor, StatusSolicitacao.ABERTA);
    }

    public Solicitacao(int id, String descricao, Solicitante solicitante, Setor setor, StatusSolicitacao status) {
        if (descricao == null || descricao.isBlank()) throw new IllegalArgumentException("Descrição da solicitação é obrigatória.");
        if (solicitante == null) throw new IllegalArgumentException("Solicitante é obrigatório.");
        if (setor == null) throw new IllegalArgumentException("Setor responsável é obrigatório.");
        if (status == null) throw new IllegalArgumentException("Status é obrigatório.");
        this.id = id;
        this.descricao = descricao.trim();
        this.solicitante = solicitante;
        this.setor = setor;
        this.status = status;
    }

    public int getId() { return id; }
    public String getDescricao() { return descricao; }
    public StatusSolicitacao getStatus() { return status; }
    public Solicitante getSolicitante() { return solicitante; }
    public Setor getSetor() { return setor; }

    // Regra de domínio: ABERTA -> EM_ATENDIMENTO -> CONCLUIDA.
    public void alterarStatus(StatusSolicitacao novoStatus) {
        if (novoStatus == null) throw new IllegalArgumentException("Novo status é obrigatório.");
        boolean transicaoValida =
                (status == StatusSolicitacao.ABERTA && novoStatus == StatusSolicitacao.EM_ATENDIMENTO)
                || (status == StatusSolicitacao.EM_ATENDIMENTO && novoStatus == StatusSolicitacao.CONCLUIDA);
        if (!transicaoValida) {
            throw new IllegalStateException("Transição inválida: " + status + " não pode mudar para " + novoStatus + ".");
        }
        this.status = novoStatus;
    }

    public void exibirDados() {
        System.out.println("Solicitação: " + id);
        System.out.println("Descrição: " + descricao);
        System.out.println("Solicitante: " + solicitante.getNome() + " (origem: " + solicitante.getSetor() + ")");
        System.out.println("Setor responsável: " + setor.getNome());
        System.out.println("Status: " + status);
        System.out.println("----------------------------------------------");
    }
}
