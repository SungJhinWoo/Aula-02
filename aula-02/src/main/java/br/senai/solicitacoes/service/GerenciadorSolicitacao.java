package br.senai.solicitacoes.service;

import br.senai.solicitacoes.dao.SolicitacaoDAO;
import br.senai.solicitacoes.model.Solicitacao;
import br.senai.solicitacoes.model.StatusSolicitacao;

import java.sql.SQLException;
import java.util.List;

// Coordena as operações do sistema e aplica as regras de negócio antes de persistir.
public class GerenciadorSolicitacao {
    private final SolicitacaoDAO dao = new SolicitacaoDAO();

    public int registrarSolicitacao(Solicitacao solicitacao) throws SQLException {
        return dao.inserir(solicitacao);
    }

    public List<Solicitacao> listarSolicitacoes() throws SQLException {
        return dao.listarTodas();
    }

    public boolean alterarStatus(int id, StatusSolicitacao novoStatus) throws SQLException {
        Solicitacao solicitacao = dao.buscarPorId(id);
        if (solicitacao == null) return false;
        StatusSolicitacao statusAnterior = solicitacao.getStatus();
        solicitacao.alterarStatus(novoStatus); // valida a transição usando a regra do domínio.
        return dao.atualizarStatus(id, statusAnterior, novoStatus);
    }

    public boolean excluir(int id) throws SQLException {
        return dao.excluir(id);
    }
}
