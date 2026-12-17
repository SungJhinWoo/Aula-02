-- SA2 - Banco de dados do Sistema de Controle de Solicitações Internas
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS setores (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL COLLATE NOCASE UNIQUE
);

CREATE TABLE IF NOT EXISTS solicitantes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL COLLATE NOCASE,
    setor_origem TEXT NOT NULL COLLATE NOCASE,
    UNIQUE(nome, setor_origem)
);

CREATE TABLE IF NOT EXISTS solicitacoes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    descricao TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('ABERTA', 'EM_ATENDIMENTO', 'CONCLUIDA')),
    solicitante_id INTEGER NOT NULL,
    setor_id INTEGER NOT NULL,
    FOREIGN KEY (solicitante_id) REFERENCES solicitantes(id),
    FOREIGN KEY (setor_id) REFERENCES setores(id)
);
