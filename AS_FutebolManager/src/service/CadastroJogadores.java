
package service;

import model.Jogador;
import util.Configuracao;
import util.Entrada;

import java.util.ArrayList;

public class CadastroJogadores {

    // Lista de jogadores cadastrados
    private final ArrayList<Jogador> jogadores;

    private final Entrada entrada;
    private final Configuracao configuracao;

    // Construtor
    public CadastroJogadores(Entrada entrada,
                             Configuracao configuracao) {

        this.jogadores = new ArrayList<>();
        this.entrada = entrada;
        this.configuracao = configuracao;
    }

    // Retorna uma cópia da lista de jogadores
    public ArrayList<Jogador> getJogadores() {
        return new ArrayList<>(jogadores);
    }

    // Retorna a quantidade de jogadores
    public int getQuantidade() {
        return jogadores.size();
    }

    // Verifica se existem jogadores suficientes
    public boolean quantidadeValida() {

        return jogadores.size() >= Configuracao.MIN_JOGADORES
                && jogadores.size() <= Configuracao.MAX_JOGADORES;
    }

    // Busca um jogador pelo nome
    public Jogador buscarPorNome(String nome) {

        for (Jogador jogador : jogadores) {

            if (jogador.getNome().equalsIgnoreCase(nome.trim())) {
                return jogador;
            }
        }

        return null;
    }

    // Cadastra um jogador diretamente
    public boolean cadastrar(String nome) {

        if (nome == null || nome.isBlank()) {
            return false;
        }

        if (jogadores.size() >= Configuracao.MAX_JOGADORES) {
            return false;
        }

        nome = nome.trim();

        if (buscarPorNome(nome) != null) {
            return false;
        }

        Jogador jogador = new Jogador(
                nome, configuracao.getSaldoInicial());

        jogadores.add(jogador);

        return true;
    }

    // CREATE - Cadastrar jogador
    public void cadastrarJogador() {

        System.out.println("\n===== CADASTRAR JOGADOR =====");

        if (jogadores.size() >= Configuracao.MAX_JOGADORES) {

            System.out.println(
                    "Limite máximo de jogadores atingido.");

            return;
        }

        String nome = entrada.lerTexto("Nome do jogador: ");

        if (cadastrar(nome)) {

            System.out.println(
                    "Jogador cadastrado com sucesso!");

        } else {

            System.out.println(
                    "Já existe um jogador com esse nome.");
        }
    }

    // READ - Listar jogadores
    public void listarJogadores() {

        System.out.println("\n===== JOGADORES CADASTRADOS =====");

        if (jogadores.isEmpty()) {

            System.out.println("Nenhum jogador cadastrado.");
            return;
        }

        for (int i = 0; i < jogadores.size(); i++) {

            Jogador jogador = jogadores.get(i);

            System.out.println(
                    (i + 1) + " - " + jogador.getNome());
        }

        System.out.println("\nTotal de jogadores: "
                + jogadores.size() + "/"
                + Configuracao.MAX_JOGADORES);
    }

    // READ - Consultar jogador pelo nome
    public void consultarJogador() {

        System.out.println("\n===== CONSULTAR JOGADOR =====");

        String nome = entrada.lerTexto("Nome do jogador: ");

        Jogador jogador = buscarPorNome(nome);

        if (jogador == null) {

            System.out.println("Jogador não encontrado.");
            return;
        }

        System.out.println("Nome: " + jogador.getNome());

        System.out.printf(
                "Saldo: R$ %,.2f%n", jogador.getSaldo());

        System.out.println("Status: " + jogador.getStatus());
    }

    // UPDATE - Editar jogador
    public void editarJogador() {

        System.out.println("\n===== EDITAR JOGADOR =====");

        if (jogadores.isEmpty()) {

            System.out.println("Nenhum jogador cadastrado.");
            return;
        }

        listarJogadores();

        int opcao = entrada.lerInteiro(
                "Selecione o jogador: ", 1, jogadores.size());

        Jogador jogador = jogadores.get(opcao - 1);

        String novoNome = entrada.lerTexto("Novo nome: ");

        Jogador existente = buscarPorNome(novoNome);

        if (existente != null && existente != jogador) {

            System.out.println(
                    "Já existe outro jogador com esse nome.");

            return;
        }

        jogador.setNome(novoNome);

        System.out.println("Jogador atualizado com sucesso!");
    }

    // DELETE - Excluir jogador
    public void excluirJogador() {

        System.out.println("\n===== EXCLUIR JOGADOR =====");

        if (jogadores.isEmpty()) {

            System.out.println("Nenhum jogador cadastrado.");
            return;
        }

        listarJogadores();

        int opcao = entrada.lerInteiro(
                "Selecione o jogador: ", 1, jogadores.size());

        Jogador jogador = jogadores.get(opcao - 1);

        boolean confirmar = entrada.confirmar(
                "Deseja excluir " + jogador.getNome() + "?");

        if (confirmar) {

            jogadores.remove(opcao - 1);

            System.out.println(
                    "Jogador excluído com sucesso!");

        } else {

            System.out.println("Exclusão cancelada.");
        }
    }

    // Limpa todos os jogadores cadastrados
    public void limpar() {
        jogadores.clear();
    }

    // Menu do CRUD de jogadores
    public void menu() {

        int opcao;

        do {

            System.out.println(
                    "\n===== CADASTRO DE JOGADORES =====");

            System.out.println("1 - Cadastrar jogador");
            System.out.println("2 - Listar jogadores");
            System.out.println("3 - Consultar jogador");
            System.out.println("4 - Editar jogador");
            System.out.println("5 - Excluir jogador");
            System.out.println("0 - Voltar");

            opcao = entrada.lerInteiro(
                    "Escolha uma opção: ", 0, 5);

            switch (opcao) {

                case 1:
                    cadastrarJogador();
                    break;

                case 2:
                    listarJogadores();
                    break;

                case 3:
                    consultarJogador();
                    break;

                case 4:
                    editarJogador();
                    break;

                case 5:
                    excluirJogador();
                    break;

                case 0:
                    System.out.println(
                            "Retornando ao menu principal.");
                    break;
            }

        } while (opcao != 0);
    }
}

