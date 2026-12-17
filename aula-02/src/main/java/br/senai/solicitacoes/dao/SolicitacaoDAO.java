package br.senai.solicitacoes.dao;

import br.senai.solicitacoes.database.Conexao;
import br.senai.solicitacoes.model.Setor;
import br.senai.solicitacoes.model.Solicitante;
import br.senai.solicitacoes.model.Solicitacao;
import br.senai.solicitacoes.model.StatusSolicitacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// DAO: concentra o acesso SQL e mantém essa responsabilidade fora das classes do domínio.
public class SolicitacaoDAO {

    public int inserir(Solicitacao solicitacao) throws SQLException {
        String sqlSolicitacao = "INSERT INTO solicitacoes(descricao, status, solicitante_id, setor_id) VALUES (?, ?, ?, ?)";
        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);
            try {
                int setorId = buscarOuCriarSetor(conexao, solicitacao.getSetor());
                int solicitanteId = buscarOuCriarSolicitante(conexao, solicitacao.getSolicitante());
                int id;
                try (PreparedStatement comando = conexao.prepareStatement(sqlSolicitacao, Statement.RETURN_GENERATED_KEYS)) {
                    comando.setString(1, solicitacao.getDescricao());
                    comando.setString(2, solicitacao.getStatus().name());
                    comando.setInt(3, solicitanteId);
                    comando.setInt(4, setorId);
                    comando.executeUpdate();
                    try (ResultSet chaves = comando.getGeneratedKeys()) {
                        if (!chaves.next()) throw new SQLException("O banco não retornou o ID da solicitação.");
                        id = chaves.getInt(1);
                    }
                }
                conexao.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                conexao.rollback();
                throw e;
            } finally {
                conexao.setAutoCommit(true);
            }
        }
    }

    private int buscarOuCriarSetor(Connection conexao, Setor setor) throws SQLException {
        String inserir = "INSERT OR IGNORE INTO setores(nome) VALUES (?)";
        try (PreparedStatement comando = conexao.prepareStatement(inserir)) {
            comando.setString(1, setor.getNome());
            comando.executeUpdate();
        }
        try (PreparedStatement comando = conexao.prepareStatement("SELECT id FROM setores WHERE nome = ? COLLATE NOCASE")) {
            comando.setString(1, setor.getNome());
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) return resultado.getInt("id");
            }
        }
        throw new SQLException("Não foi possível localizar ou cadastrar o setor.");
    }

    // Reutiliza o solicitante quando nome e setor de origem forem iguais, sem criar duplicatas.
    private int buscarOuCriarSolicitante(Connection conexao, Solicitante solicitante) throws SQLException {
        String inserir = "INSERT OR IGNORE INTO solicitantes(nome, setor_origem) VALUES (?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(inserir)) {
            comando.setString(1, solicitante.getNome());
            comando.setString(2, solicitante.getSetor());
            comando.executeUpdate();
        }
        String consulta = "SELECT id FROM solicitantes WHERE nome = ? COLLATE NOCASE AND setor_origem = ? COLLATE NOCASE";
        try (PreparedStatement comando = conexao.prepareStatement(consulta)) {
            comando.setString(1, solicitante.getNome());
            comando.setString(2, solicitante.getSetor());
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) return resultado.getInt("id");
            }
        }
        throw new SQLException("Não foi possível localizar ou cadastrar o solicitante.");
    }

    public List<Solicitacao> listarTodas() throws SQLException {
        String sql = """
            SELECT s.id, s.descricao, s.status,
                   p.id AS solicitante_id, p.nome AS solicitante_nome, p.setor_origem,
                   t.id AS setor_id, t.nome AS setor_nome
            FROM solicitacoes s
            JOIN solicitantes p ON p.id = s.solicitante_id
            JOIN setores t ON t.id = s.setor_id
            ORDER BY s.id
            """;
        List<Solicitacao> lista = new ArrayList<>();
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                Solicitante solicitante = new Solicitante(
                        resultado.getInt("solicitante_id"),
                        resultado.getString("solicitante_nome"),
                        resultado.getString("setor_origem"));
                Setor setor = new Setor(resultado.getInt("setor_id"), resultado.getString("setor_nome"));
                lista.add(new Solicitacao(
                        resultado.getInt("id"),
                        resultado.getString("descricao"),
                        solicitante,
                        setor,
                        StatusSolicitacao.valueOf(resultado.getString("status"))));
            }
        }
        return lista;
    }

    public Solicitacao buscarPorId(int id) throws SQLException {
        for (Solicitacao solicitacao : listarTodas()) {
            if (solicitacao.getId() == id) return solicitacao;
        }
        return null;
    }

    // A atualização é condicional ao status anterior para evitar sobrescrever uma mudança concorrente.
    public boolean atualizarStatus(int id, StatusSolicitacao statusAtual, StatusSolicitacao novoStatus) throws SQLException {
        String sql = "UPDATE solicitacoes SET status = ? WHERE id = ? AND status = ?";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, novoStatus.name());
            comando.setInt(2, id);
            comando.setString(3, statusAtual.name());
            return comando.executeUpdate() == 1;
        }
    }

    public boolean excluir(int id) throws SQLException {
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement("DELETE FROM solicitacoes WHERE id = ?")) {
            comando.setInt(1, id);
            return comando.executeUpdate() == 1;
        }
    }
}
