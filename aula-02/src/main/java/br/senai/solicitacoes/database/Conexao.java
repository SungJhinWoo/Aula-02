package br.senai.solicitacoes.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Conexao {
    private static final String URL = "jdbc:sqlite:database/solicitacoes.db";

    private Conexao() { }

    public static Connection conectar() throws SQLException {
        try {
            Files.createDirectories(Path.of("database"));
        } catch (Exception e) {
            throw new SQLException("Não foi possível criar a pasta database.", e);
        }
        Connection conexao = DriverManager.getConnection(URL);
        try (Statement comando = conexao.createStatement()) {
            comando.execute("PRAGMA foreign_keys = ON");
        }
        return conexao;
    }

    public static void criarTabelas() throws SQLException {
        try (Connection conexao = conectar(); Statement comando = conexao.createStatement()) {
            comando.execute("""
                CREATE TABLE IF NOT EXISTS setores (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL COLLATE NOCASE UNIQUE
                )
                """);
            comando.execute("""
                CREATE TABLE IF NOT EXISTS solicitantes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL COLLATE NOCASE,
                    setor_origem TEXT NOT NULL COLLATE NOCASE,
                    UNIQUE(nome, setor_origem)
                )
                """);
            comando.execute("""
                CREATE TABLE IF NOT EXISTS solicitacoes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    descricao TEXT NOT NULL,
                    status TEXT NOT NULL CHECK (status IN ('ABERTA', 'EM_ATENDIMENTO', 'CONCLUIDA')),
                    solicitante_id INTEGER NOT NULL,
                    setor_id INTEGER NOT NULL,
                    FOREIGN KEY (solicitante_id) REFERENCES solicitantes(id),
                    FOREIGN KEY (setor_id) REFERENCES setores(id)
                )
                """);
        }
    }
}
