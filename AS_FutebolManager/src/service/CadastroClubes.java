
package service;

import model.Clube;
import util.Configuracao;
import util.Entrada;

import java.util.ArrayList;

public class CadastroClubes {

    // Lista de clubes cadastrados
    private final ArrayList<Clube> clubes;

    private final Entrada entrada;

    // Construtor
    public CadastroClubes(Entrada entrada) {

        this.clubes = new ArrayList<>();
        this.entrada = entrada;
    }

    // Retorna uma cópia da lista de clubes
    public ArrayList<Clube> getClubes() {
        return new ArrayList<>(clubes);
    }

    // Retorna a quantidade de clubes
    public int getQuantidade() {
        return clubes.size();
    }

    // Verifica se existem clubes suficientes
    public boolean quantidadeValida() {

        return clubes.size() >= Configuracao.MIN_CLUBES
                && clubes.size() <= Configuracao.MAX_CLUBES;
    }

    // Busca um clube pelo nome
    public Clube buscarPorNome(String nome) {

        if (nome == null) {
            return null;
        }

        for (Clube clube : clubes) {

            if (clube.getNome().equalsIgnoreCase(nome.trim())) {
                return clube;
            }
        }

        return null;
    }

    // Cadastra um clube diretamente
    public boolean cadastrar(String nome,
                             double valorAquisicao,
                             double taxaMandoBase) {

        if (nome == null || nome.isBlank()) {
            return false;
        }

        if (clubes.size() >= Configuracao.MAX_CLUBES) {
            return false;
        }

        if (!Double.isFinite(valorAquisicao)
                || valorAquisicao <= 0) {
            return false;
        }

        if (!Double.isFinite(taxaMandoBase)
                || taxaMandoBase <= 0) {
            return false;
        }

        nome = nome.trim();

        if (buscarPorNome(nome) != null) {
            return false;
        }

        Clube clube = new Clube(
                nome, valorAquisicao, taxaMandoBase);

        clubes.add(clube);

        return true;
    }

    // CREATE - Cadastrar clube
    public void cadastrarClube() {

        System.out.println("\n===== CADASTRAR CLUBE =====");

        if (clubes.size() >= Configuracao.MAX_CLUBES) {

            System.out.println(
                    "Limite máximo de clubes atingido.");

            return;
        }

        String nome = entrada.lerTexto("Nome do clube: ");

        if (buscarPorNome(nome) != null) {

            System.out.println(
                    "Já existe um clube com esse nome.");

            return;
        }

        double valorAquisicao = entrada.lerDoublePositivo(
                "Valor de aquisição: R$ ");

        double taxaMandoBase = entrada.lerDoublePositivo(
                "Taxa de mando base: R$ ");

        if (cadastrar(nome, valorAquisicao, taxaMandoBase)) {

            System.out.println(
                    "Clube cadastrado com sucesso!");

        } else {

            System.out.println(
                    "Não foi possível cadastrar o clube.");
        }
    }

    // READ - Listar clubes
    public void listarClubes() {

        System.out.println("\n===== CLUBES CADASTRADOS =====");

        if (clubes.isEmpty()) {

            System.out.println("Nenhum clube cadastrado.");
            return;
        }

        for (int i = 0; i < clubes.size(); i++) {

            Clube clube = clubes.get(i);

            System.out.printf(
                    "%d - %s | Aquisição: R$ %,.2f"
                            + " | Taxa de mando: R$ %,.2f%n",
                    i + 1,
                    clube.getNome(),
                    clube.getValorAquisicao(),
                    clube.getTaxaMandoBase());
        }

        System.out.println("\nTotal de clubes: "
                + clubes.size() + "/"
                + Configuracao.MAX_CLUBES);
    }

    // READ - Consultar clube pelo nome
    public void consultarClube() {

        System.out.println("\n===== CONSULTAR CLUBE =====");

        String nome = entrada.lerTexto("Nome do clube: ");

        Clube clube = buscarPorNome(nome);

        if (clube == null) {

            System.out.println("Clube não encontrado.");
            return;
        }

        System.out.println("Nome: " + clube.getNome());

        System.out.printf(
                "Valor de aquisição: R$ %,.2f%n",
                clube.getValorAquisicao());

        System.out.printf(
                "Taxa de mando base: R$ %,.2f%n",
                clube.getTaxaMandoBase());

        System.out.printf(
                "Multiplicador: %.1f%n",
                clube.getMultiplicador());

        System.out.printf(
                "Taxa de mando atual: R$ %,.2f%n",
                clube.calcularTaxaMando());

        if (clube.estaDisponivel()) {

            System.out.println("Proprietário: Banco");

        } else {

            System.out.println("Proprietário: "
                    + clube.getProprietario().getNome());
        }
    }

    // UPDATE - Editar clube
    public void editarClube() {

        System.out.println("\n===== EDITAR CLUBE =====");

        if (clubes.isEmpty()) {

            System.out.println("Nenhum clube cadastrado.");
            return;
        }

        listarClubes();

        int opcao = entrada.lerInteiro(
                "Selecione o clube: ", 1, clubes.size());

        Clube clube = clubes.get(opcao - 1);

        String novoNome = entrada.lerTexto("Novo nome: ");

        Clube existente = buscarPorNome(novoNome);

        if (existente != null && existente != clube) {

            System.out.println(
                    "Já existe outro clube com esse nome.");

            return;
        }

        double novoValor = entrada.lerDoublePositivo(
                "Novo valor de aquisição: R$ ");

        double novaTaxa = entrada.lerDoublePositivo(
                "Nova taxa de mando base: R$ ");

        clube.setNome(novoNome);
        clube.setValorAquisicao(novoValor);
        clube.setTaxaMandoBase(novaTaxa);

        System.out.println("Clube atualizado com sucesso!");
    }

    // DELETE - Excluir clube
    public void excluirClube() {

        System.out.println("\n===== EXCLUIR CLUBE =====");

        if (clubes.isEmpty()) {

            System.out.println("Nenhum clube cadastrado.");
            return;
        }

        listarClubes();

        int opcao = entrada.lerInteiro(
                "Selecione o clube: ", 1, clubes.size());

        Clube clube = clubes.get(opcao - 1);

        boolean confirmar = entrada.confirmar(
                "Deseja excluir " + clube.getNome() + "?");

        if (confirmar) {

            clubes.remove(opcao - 1);

            System.out.println(
                    "Clube excluído com sucesso!");

        } else {

            System.out.println("Exclusão cancelada.");
        }
    }

    // Retorna os clubes disponíveis para aquisição
    public ArrayList<Clube> getClubesDisponiveis() {

        ArrayList<Clube> disponiveis = new ArrayList<>();

        for (Clube clube : clubes) {

            if (clube.estaDisponivel()) {
                disponiveis.add(clube);
            }
        }

        return disponiveis;
    }

    // Limpa todos os clubes cadastrados
    public void limpar() {
        clubes.clear();
    }

    // Menu do CRUD de clubes
    public void menu() {

        int opcao;

        do {

            System.out.println(
                    "\n===== CADASTRO DE CLUBES =====");

            System.out.println("1 - Cadastrar clube");
            System.out.println("2 - Listar clubes");
            System.out.println("3 - Consultar clube");
            System.out.println("4 - Editar clube");
            System.out.println("5 - Excluir clube");
            System.out.println("0 - Voltar");

            opcao = entrada.lerInteiro(
                    "Escolha uma opção: ", 0, 5);

            switch (opcao) {

                case 1:
                    cadastrarClube();
                    break;

                case 2:
                    listarClubes();
                    break;

                case 3:
                    consultarClube();
                    break;

                case 4:
                    editarClube();
                    break;

                case 5:
                    excluirClube();
                    break;

                case 0:
                    System.out.println(
                            "Retornando ao menu principal.");
                    break;
            }

        } while (opcao != 0);
    }
}

