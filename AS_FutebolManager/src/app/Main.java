
package app;

import estruturas.Tabuleiro;
import service.CadastroJogadores;
import service.CadastroClubes;
import service.DadosTeste;
import service.Partida;
import service.RelatorioFinal;
import util.Configuracao;
import util.Entrada;

public class Main {

    public static void main(String[] args) {

        Entrada entrada = new Entrada();
        Configuracao configuracao = new Configuracao();

        CadastroJogadores cadastroJogadores =
                new CadastroJogadores(entrada, configuracao);

        CadastroClubes cadastroClubes =
                new CadastroClubes(entrada);

        Tabuleiro tabuleiro = new Tabuleiro();

        int opcao;

        do {

            System.out.println("\n====================================");
            System.out.println("         FUTEBOL MANAGER");
            System.out.println("====================================");
            System.out.println("Equipe: NOME DA EQUIPE");
            System.out.println("====================================");

            System.out.println("1 - Cadastro de jogadores");
            System.out.println("2 - Cadastro de clubes");
            System.out.println("3 - Configurações");
            System.out.println("4 - Carregar dados de teste");
            System.out.println("5 - Exibir tabuleiro");
            System.out.println("6 - Iniciar partida");
            System.out.println("0 - Sair");

            opcao = entrada.lerInteiro(
                    "Escolha uma opção: ", 0, 6);

            switch (opcao) {

                case 1:
                    cadastroJogadores.menu();
                    break;

                case 2:
                    cadastroClubes.menu();
                    break;

                case 3:
                    menuConfiguracoes(entrada, configuracao);
                    break;

                case 4:

                    if (entrada.confirmar(
                            "Substituir os cadastros pelos dados de teste?")) {

                        DadosTeste.carregar(
                                cadastroJogadores,
                                cadastroClubes);
                    }

                    break;

                case 5:

                    if (cadastroClubes.quantidadeValida()) {

                        tabuleiro.montarTabuleiro(
                                cadastroClubes.getClubes());

                        tabuleiro.exibirTabuleiro();

                    } else {

                        System.out.println(
                                "Cadastre entre 10 e 40 clubes.");
                    }

                    break;

                case 6:

                    iniciarPartida(
                            cadastroJogadores,
                            cadastroClubes,
                            configuracao,
                            entrada);

                    break;

                case 0:

                    System.out.println(
                            "Sistema encerrado. Até logo!");

                    break;
            }

        } while (opcao != 0);

        entrada.fechar();
    }

    // Inicia uma nova partida
    private static void iniciarPartida(
            CadastroJogadores cadastroJogadores,
            CadastroClubes cadastroClubes,
            Configuracao configuracao,
            Entrada entrada) {

        // Valida a quantidade de jogadores
        if (!cadastroJogadores.quantidadeValida()) {

            System.out.println(
                    "Cadastre entre 2 e 6 jogadores.");

            return;
        }

        // Valida a quantidade de clubes
        if (!cadastroClubes.quantidadeValida()) {

            System.out.println(
                    "Cadastre entre 10 e 40 clubes.");

            return;
        }

        System.out.println("\n===== NOVA PARTIDA =====");

        System.out.println("Quantidade de jogadores: "
                + cadastroJogadores.getQuantidade());

        System.out.println("Quantidade de clubes: "
                + cadastroClubes.getQuantidade());

        configuracao.exibirConfiguracoes();

        if (!entrada.confirmar("Deseja iniciar a partida?")) {

            return;
        }

        // Define a semente para os sorteios
        long seed;

        if (entrada.confirmar("Deseja informar uma seed?")) {

            seed = entrada.lerInteiro("Informe a seed: ");

        } else {

            seed = System.currentTimeMillis();
        }

        System.out.println("Seed utilizada: " + seed);

        // Cria a partida
        Partida partida = new Partida(
                cadastroJogadores,
                cadastroClubes,
                configuracao,
                entrada,
                seed);

        // Executa o menu da partida
        partida.menu();

        // Exibe o ranking e o relatório final
        RelatorioFinal relatorio = new RelatorioFinal();

        relatorio.exibirRelatorio(partida);
    }

    // Menu de configurações
    private static void menuConfiguracoes(
            Entrada entrada,
            Configuracao configuracao) {

        int opcao;

        do {

            System.out.println("\n====================================");
            System.out.println("          CONFIGURAÇÕES");
            System.out.println("====================================");

            System.out.println("1 - Exibir configurações");
            System.out.println("2 - Alterar saldo inicial");
            System.out.println("3 - Alterar patrocínio");
            System.out.println("4 - Alterar limite de rodadas");
            System.out.println("5 - Alterar limite do histórico");
            System.out.println("6 - Restaurar configurações padrão");
            System.out.println("0 - Voltar");

            opcao = entrada.lerInteiro(
                    "Escolha uma opção: ", 0, 6);

            switch (opcao) {

                case 1:

                    configuracao.exibirConfiguracoes();

                    break;

                case 2:

                    double saldo = entrada.lerDoublePositivo(
                            "Informe o novo saldo inicial: ");

                    configuracao.setSaldoInicial(saldo);

                    System.out.println("Saldo inicial atualizado.");

                    break;

                case 3:

                    double patrocinio = entrada.lerDoublePositivo(
                            "Informe o novo valor do patrocínio: ");

                    configuracao.setPatrocinio(patrocinio);

                    System.out.println("Patrocínio atualizado.");

                    break;

                case 4:

                    int rodadas = entrada.lerInteiroPositivo(
                            "Informe o limite de rodadas: ");

                    configuracao.setLimiteRodadas(rodadas);

                    System.out.println("Limite de rodadas atualizado.");

                    break;

                case 5:

                    int historico = entrada.lerInteiroPositivo(
                            "Informe o limite do histórico: ");

                    configuracao.setLimiteHistorico(historico);

                    System.out.println("Limite do histórico atualizado.");

                    break;

                case 6:

                    configuracao.restaurarPadrao();

                    System.out.println(
                            "Configurações padrão restauradas.");

                    break;

                case 0:

                    System.out.println("Retornando ao menu principal.");

                    break;
            }

        } while (opcao != 0);
    }
}
