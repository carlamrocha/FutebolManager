
package service;

import estruturas.Baralho;
import estruturas.Fila;
import estruturas.Historico;
import estruturas.Tabuleiro;

import model.Clube;
import model.Jogador;

import util.Configuracao;
import util.Dados;
import util.Entrada;

import java.util.ArrayList;
import java.util.Random;

public class Partida {

    private final Entrada entrada;
    private final Configuracao configuracao;

    private final ArrayList<Jogador> jogadores;

    private final Tabuleiro tabuleiro;
    private final Fila<Jogador> filaTurnos;
    private final Historico historico;
    private final Baralho baralho;

    private final Dados dados;
    private final Financeiro financeiro;
    private final Movimentacao movimentacao;
    private final GerenciadorClubes gerenciadorClubes;
    private final SerieB serieB;
    private final Leilao leilao;
    private final EfeitosCartas efeitosCartas;
    private final EfeitosCasas efeitosCasas;

    private int rodadaAtual;
    private int rodadasConcluidas;
    private int totalTurnos;

    private boolean encerrada;
    private boolean modoAutomatico;

    private String motivoEncerramento;

    private final long seed;

    // Construtor
    public Partida(
            CadastroJogadores cadastroJogadores,
            CadastroClubes cadastroClubes,
            Configuracao configuracao,
            Entrada entrada,
            long seed) {

        this.entrada = entrada;
        this.configuracao = configuracao;
        this.seed = seed;

        this.jogadores = new ArrayList<>();

        // Cria jogadores com o saldo inicial configurado
        for (Jogador jogador :
                cadastroJogadores.getJogadores()) {

            jogadores.add(new Jogador(
                    jogador.getNome(),
                    configuracao.getSaldoInicial()));
        }

        // Restaura os clubes para uma nova partida
        for (Clube clube : cadastroClubes.getClubes()) {

            clube.devolverAoBanco();
        }

        // Inicializa as estruturas de dados
        this.tabuleiro = new Tabuleiro();

        tabuleiro.montarTabuleiro(
                cadastroClubes.getClubes());

        this.filaTurnos = new Fila<>();

        this.historico = new Historico(
                configuracao.getLimiteHistorico());

        this.baralho = new Baralho(new Random(seed));

        // Inicializa os dados
        this.dados = new Dados();

        dados.definirSeed(seed);

        // Inicializa os serviços
        this.financeiro = new Financeiro();

        this.movimentacao = new Movimentacao(
                tabuleiro, configuracao);

        this.gerenciadorClubes = new GerenciadorClubes(
                financeiro, entrada, configuracao);

        this.serieB = new SerieB(
                tabuleiro, movimentacao);

        this.leilao = new Leilao(
                cadastroClubes,
                gerenciadorClubes,
                entrada);

        leilao.definirSeed(seed);

        this.efeitosCartas = new EfeitosCartas(
                baralho,
                financeiro,
                movimentacao,
                serieB);

        this.efeitosCasas = new EfeitosCasas(
                gerenciadorClubes,
                serieB,
                leilao,
                efeitosCartas);

        // Inicializa os controles da partida
        this.rodadaAtual = 1;
        this.rodadasConcluidas = 0;
        this.totalTurnos = 0;

        this.encerrada = false;
        this.modoAutomatico = false;
        this.motivoEncerramento = "";

        // Posiciona todos os jogadores no Início
        movimentacao.posicionarJogadores(jogadores);

        // Organiza os turnos da primeira rodada
        prepararRodada();
    }

    // Prepara a fila de turnos de uma rodada
    private void prepararRodada() {

        filaTurnos.limpar();

        for (Jogador jogador : jogadores) {

            if (!jogador.estaEliminado()) {

                filaTurnos.enfileirar(jogador);
            }
        }
    }

    // Executa o próximo turno
    public void jogarProximoTurno() {

        if (encerrada) {

            System.out.println(
                    "A partida já foi encerrada.");

            return;
        }

        // Verifica se a partida deve terminar
        if (contarNaoEliminados() <= 1) {

            encerrarPartida(
                    "Restou apenas um jogador "
                            + "ou nenhum jogador não eliminado.");

            return;
        }

        // Retira o próximo jogador da fila
        Jogador jogador = filaTurnos.desenfileirar();

        if (jogador == null) {
            return;
        }

        System.out.println(
                "\n====================================");

        System.out.println("RODADA " + rodadaAtual);

        System.out.println("Jogador: "
                + jogador.getNome());

        System.out.println("Status: "
                + jogador.getStatus());

        System.out.println("Posição inicial: "
                + jogador.getPosicaoAtual().getNome());

        double saldoAnterior = jogador.getSaldo();

        int temporadasAnteriores =
                jogador.getTemporadasCompletas();

        int voltasAnteriores =
                jogador.getVoltasPendentes();

        System.out.printf(
                "Saldo inicial do turno: R$ %,.2f%n",
                saldoAnterior);

        System.out.println(
                "====================================");

        // Lança os dois dados
        dados.lancar(entrada);

        String efeito;

        // Verifica se o jogador está na Série B
        if (serieB.estaRebaixado(jogador)) {

            boolean movimentou =
                    serieB.processarTurno(jogador, dados);

            if (movimentou) {

                efeito = "Retorno à Série A. ";

                efeito += efeitosCasas.processarCasa(
                        jogador, jogadores);

            } else if (serieB.estaRebaixado(jogador)) {

                efeito = "Permaneceu na Série B.";

            } else {

                efeito = "Liberado da Série B "
                        + "sem movimentação.";
            }

        } else {

            // Turno normal
            movimentacao.avancar(
                    jogador, dados.getSoma());

            efeito = efeitosCasas.processarCasa(
                    jogador, jogadores);
        }

        // Complementa o efeito com informações de patrocínio
        int novasTemporadas =
                jogador.getTemporadasCompletas()
                        - temporadasAnteriores;

        if (novasTemporadas > 0) {

            efeito += " Patrocínio recebido.";

            efeito += " Temporadas completadas: "
                    + novasTemporadas + ".";
        }

        if (jogador.getVoltasPendentes()
                != voltasAnteriores) {

            efeito += " Voltas pendentes: "
                    + jogador.getVoltasPendentes() + ".";
        }

        // Complementa o histórico com a variação do saldo
        double variacaoSaldo =
                jogador.getSaldo() - saldoAnterior;

        efeito += String.format(
                " Variação do saldo: R$ %,.2f.",
                variacaoSaldo);

        // Registra a jogada no histórico
        historico.registrarJogada(
                rodadaAtual,
                jogador.getNome(),
                dados.getDado1(),
                dados.getDado2(),
                jogador.getPosicaoAtual().getNome(),
                efeito);

        totalTurnos++;

        // Remove jogadores eliminados das filas
        removerEliminadosDasFilas();

        // Exibe o resumo do turno
        System.out.println("\n===== RESUMO DO TURNO =====");

        System.out.println("Rodada: " + rodadaAtual);

        System.out.println("Jogador: "
                + jogador.getNome());

        System.out.println("Dados: "
                + dados.getDado1() + " + "
                + dados.getDado2() + " = "
                + dados.getSoma());

        System.out.println("Destino final: "
                + jogador.getPosicaoAtual().getNome());

        System.out.println("Efeito: " + efeito);

        System.out.printf(
                "Saldo anterior: R$ %,.2f%n",
                saldoAnterior);

        System.out.printf(
                "Saldo final: R$ %,.2f%n",
                jogador.getSaldo());

        System.out.println("Status: "
                + jogador.getStatus());

        // Controla o encerramento da rodada e da partida
        verificarFimDoTurno();
    }

    // Remove jogadores falidos das filas
    private void removerEliminadosDasFilas() {

        for (Jogador jogador : jogadores) {

            if (jogador.estaEliminado()) {

                filaTurnos.remover(jogador);

                serieB.removerEliminado(jogador);
            }
        }
    }

    // Verifica se a rodada ou a partida terminou
    private void verificarFimDoTurno() {

        if (filaTurnos.estaVazia()) {

            rodadasConcluidas++;

            System.out.println(
                    "\nRodada " + rodadaAtual
                            + " concluída!");
        }

        // Verifica a quantidade de sobreviventes
        if (contarNaoEliminados() <= 1) {

            encerrarPartida(
                    "Restou apenas um jogador "
                            + "ou nenhum jogador não eliminado.");

            return;
        }

        // Verifica o limite de rodadas
        if (rodadasConcluidas
                >= configuracao.getLimiteRodadas()) {

            encerrarPartida(
                    "Limite máximo de rodadas atingido.");

            return;
        }

        // Inicia uma nova rodada
        if (filaTurnos.estaVazia()) {

            rodadaAtual++;

            prepararRodada();

            System.out.println(
                    "\nIniciando rodada " + rodadaAtual);
        }
    }

    // Conta todos os jogadores não eliminados
    // Inclui os jogadores da Série B
    public int contarNaoEliminados() {

        int quantidade = 0;

        for (Jogador jogador : jogadores) {

            if (!jogador.estaEliminado()) {

                quantidade++;
            }
        }

        return quantidade;
    }

    // Exibe a situação atual da partida
    public void exibirEstadoJogo() {

        System.out.println(
                "\n===== ESTADO ATUAL DO JOGO =====");

        System.out.println("Rodada atual: "
                + rodadaAtual);

        System.out.println("Rodadas concluídas: "
                + rodadasConcluidas);

        System.out.println("Limite de rodadas: "
                + configuracao.getLimiteRodadas());

        System.out.println("Total de turnos: "
                + totalTurnos);

        System.out.println("Jogadores não eliminados: "
                + contarNaoEliminados());

        System.out.println("Jogadores eliminados: "
                + financeiro.getTotalEliminados());

        System.out.println("Seed: " + seed);

        for (Jogador jogador : jogadores) {

            System.out.println(
                    "\n--------------------------------");

            System.out.println("Jogador: "
                    + jogador.getNome());

            System.out.println("Status: "
                    + jogador.getStatus());

            System.out.println("Posição: "
                    + jogador.getPosicaoAtual().getNome());

            System.out.printf(
                    "Saldo: R$ %,.2f%n",
                    jogador.getSaldo());

            System.out.printf(
                    "Patrimônio: R$ %,.2f%n",
                    jogador.getPatrimonio());

            System.out.println("Temporadas completas: "
                    + jogador.getTemporadasCompletas());

            System.out.println("Voltas pendentes: "
                    + jogador.getVoltasPendentes());

            System.out.println("Rebaixamentos: "
                    + jogador.getRebaixamentos());

            System.out.printf(
                    "Total recebido em taxas: R$ %,.2f%n",
                    jogador.getTotalRecebidoTaxas());

            System.out.println("Clubes adquiridos: "
                    + jogador.getClubes().size());

            for (Clube clube : jogador.getClubes()) {

                System.out.printf(
                        " - %s | Multiplicador: %.1f%n",
                        clube.getNome(),
                        clube.getMultiplicador());
            }
        }

        exibirFilaTurnos();

        serieB.exibirFila();
    }

    // Exibe os jogadores que ainda jogarão na rodada
    public void exibirFilaTurnos() {

        System.out.println("\n===== FILA DE TURNOS =====");

        if (filaTurnos.estaVazia()) {

            System.out.println("Fila vazia.");

            return;
        }

        int posicao = 1;

        for (Jogador jogador :
                filaTurnos.listarElementos()) {

            System.out.println(
                    posicao + " - "
                            + jogador.getNome());

            posicao++;
        }
    }

    // Ativa ou desativa o modo automático
    public void setModoAutomatico(boolean ativo) {

        this.modoAutomatico = ativo;

        gerenciadorClubes.setModoAutomatico(ativo);

        leilao.setModoAutomatico(ativo);

        if (ativo) {

            dados.setModoManual(false);
        }
    }

    // Executa automaticamente até o fim
    public void jogarAutomaticamente() {

        setModoAutomatico(true);

        while (!encerrada) {

            jogarProximoTurno();
        }
    }

    // Permite escolher uma carta para o modo de teste
    private void escolherCartaTopo() {

        System.out.println(
                "\n===== ESCOLHER CARTA DO TOPO =====");

        baralho.exibirBaralho();

        int id = entrada.lerInteiro(
                "Informe o número da carta: ", 1, 12);

        if (baralho.definirCartaTopo(id)) {

            System.out.println(
                    "Carta " + id
                            + " posicionada no topo.");

        } else {

            System.out.println(
                    "A carta não está disponível no baralho.");
        }
    }

    // Menu de execução da partida
    public void menu() {

        System.out.println(
                "\n===== PARTIDA INICIADA =====");

        System.out.println("Seed utilizada: " + seed);

        while (!encerrada) {

            System.out.println(
                    "\n========== FUTEBOL MANAGER ==========");

            System.out.println("Rodada: " + rodadaAtual
                    + "/" + configuracao.getLimiteRodadas());

            Jogador proximo = filaTurnos.consultarInicio();

            if (proximo != null) {

                System.out.println("Próximo jogador: "
                        + proximo.getNome());
            }

            System.out.println(
                    "1 - Jogar próximo turno");

            System.out.println(
                    "2 - Exibir histórico");

            System.out.println(
                    "3 - Exibir estado do jogo");

            System.out.println(
                    "4 - Exibir tabuleiro");

            System.out.println(
                    "5 - Alternar modo de dados manuais");

            System.out.println(
                    "6 - Escolher carta do topo");

            System.out.println(
                    "7 - Alternar decisões automáticas");

            System.out.println(
                    "8 - Executar partida automaticamente");

            System.out.println(
                    "0 - Encerrar partida");

            int opcao = entrada.lerInteiro(
                    "Escolha uma opção: ", 0, 8);

            switch (opcao) {

                case 1:

                    jogarProximoTurno();

                    break;

                case 2:

                    historico.exibirHistorico();

                    break;

                case 3:

                    exibirEstadoJogo();

                    break;

                case 4:

                    tabuleiro.exibirTabuleiro();

                    break;

                case 5:

                    dados.setModoManual(
                            !dados.isModoManual());

                    System.out.println(
                            "Dados manuais: "
                                    + (dados.isModoManual()
                                    ? "ATIVADO" : "DESATIVADO"));

                    break;

                case 6:

                    escolherCartaTopo();

                    break;

                case 7:

                    setModoAutomatico(!modoAutomatico);

                    System.out.println(
                            "Decisões automáticas: "
                                    + (modoAutomatico
                                    ? "ATIVADAS" : "DESATIVADAS"));

                    break;

                case 8:

                    if (entrada.confirmar(
                            "Executar até o fim da partida?")) {

                        jogarAutomaticamente();
                    }

                    break;

                case 0:

                    if (entrada.confirmar(
                            "Deseja encerrar a partida?")) {

                        encerrarPartida(
                                "Encerramento solicitado "
                                        + "pelo usuário.");
                    }

                    break;

                default:

                    break;
            }
        }
    }

    // Encerra a partida
    public void encerrarPartida(String motivo) {

        if (encerrada) {
            return;
        }

        encerrada = true;

        motivoEncerramento = motivo;

        System.out.println(
                "\n====================================");

        System.out.println("PARTIDA ENCERRADA");

        System.out.println("Motivo: "
                + motivoEncerramento);

        System.out.println("Rodadas concluídas: "
                + rodadasConcluidas);

        System.out.println("Total de turnos: "
                + totalTurnos);

        System.out.println(
                "====================================");
    }

    // Getters para o relatório final

    public ArrayList<Jogador> getJogadores() {

        return new ArrayList<>(jogadores);
    }

    public Historico getHistorico() {
        return historico;
    }

    public GerenciadorClubes getGerenciadorClubes() {

        return gerenciadorClubes;
    }

    public Financeiro getFinanceiro() {
        return financeiro;
    }

    public int getRodadaAtual() {
        return rodadaAtual;
    }

    public int getRodadasConcluidas() {
        return rodadasConcluidas;
    }

    public int getTotalTurnos() {
        return totalTurnos;
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public String getMotivoEncerramento() {

        return motivoEncerramento;
    }

    public long getSeed() {
        return seed;
    }

    public Clube getClubeMaiorTaxa() {

        return gerenciadorClubes.getClubeMaiorTaxa();
    }

    public double getMaiorTaxaCobrada() {

        return gerenciadorClubes.getMaiorTaxaCobrada();
    }
}

