package br.senai.solicitacoes.app;

import br.senai.solicitacoes.database.Conexao;
import br.senai.solicitacoes.model.Setor;
import br.senai.solicitacoes.model.Solicitante;
import br.senai.solicitacoes.model.Solicitacao;
import br.senai.solicitacoes.model.StatusSolicitacao;
import br.senai.solicitacoes.service.GerenciadorSolicitacao;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner entrada = new Scanner(System.in);
    private static final GerenciadorSolicitacao gerenciador = new GerenciadorSolicitacao();

    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
            System.out.println("Banco de dados conectado e tabelas verificadas.");
            executarMenu();
        } catch (SQLException e) {
            System.out.println("Não foi possível iniciar o sistema: " + e.getMessage());
        }
    }

    private static void executarMenu() throws SQLException {
        int opcao;
        do {
            System.out.println("\n===== SISTEMA DE CONTROLE DE SOLICITAÇÕES =====");
            System.out.println("1 - Cadastrar solicitação");
            System.out.println("2 - Listar solicitações");
            System.out.println("3 - Alterar status");
            System.out.println("4 - Excluir solicitação");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha: ");
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> alterarStatus();
                    case 4 -> excluir();
                    case 0 -> System.out.println("Sistema encerrado. Os dados permanecem salvos em database/solicitacoes.db.");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Não foi possível realizar a operação: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private static void cadastrar() throws SQLException {
        System.out.print("Nome do solicitante: ");
        String nome = entrada.nextLine();
        System.out.print("Setor de origem do solicitante: ");
        String origem = entrada.nextLine();
        System.out.print("Descrição da solicitação: ");
        String descricao = entrada.nextLine();
        System.out.print("Setor responsável: ");
        String setorResponsavel = entrada.nextLine();

        Solicitante solicitante = new Solicitante(nome, origem);
        Setor setor = new Setor(setorResponsavel);
        Solicitacao solicitacao = new Solicitacao(descricao, solicitante, setor);
        int id = gerenciador.registrarSolicitacao(solicitacao);
        System.out.println("Solicitação cadastrada com sucesso! ID: " + id);
        System.out.println("Se o solicitante já existia com o mesmo nome e setor de origem, o cadastro foi reutilizado.");
    }

    private static void listar() throws SQLException {
        List<Solicitacao> solicitacoes = gerenciador.listarSolicitacoes();
        System.out.println("\n===== SOLICITAÇÕES SALVAS NO BANCO =====");
        if (solicitacoes.isEmpty()) {
            System.out.println("Nenhuma solicitação cadastrada.");
            return;
        }
        for (Solicitacao solicitacao : solicitacoes) solicitacao.exibirDados();
    }

    private static void alterarStatus() throws SQLException {
        int id = lerInteiro("ID da solicitação: ");
        System.out.println("1 - ABERTA");
        System.out.println("2 - EM_ATENDIMENTO");
        System.out.println("3 - CONCLUIDA");
        int escolha = lerInteiro("Novo status: ");
        if (escolha < 1 || escolha > 3) {
            System.out.println("Status inválido.");
            return;
        }
        StatusSolicitacao novoStatus = StatusSolicitacao.values()[escolha - 1];
        boolean atualizou = gerenciador.alterarStatus(id, novoStatus);
        System.out.println(atualizou ? "Status atualizado e salvo." : "Solicitação não encontrada ou alterada por outra operação. Consulte a lista.");
    }

    private static void excluir() throws SQLException {
        int id = lerInteiro("ID da solicitação para excluir: ");
        System.out.println(gerenciador.excluir(id) ? "Solicitação excluída." : "Solicitação não encontrada.");
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String valor = entrada.nextLine();
            try { return Integer.parseInt(valor.trim()); }
            catch (NumberFormatException e) { System.out.println("Digite um número inteiro válido."); }
        }
    }
}
