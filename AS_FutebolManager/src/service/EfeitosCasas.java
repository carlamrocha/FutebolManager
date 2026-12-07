
package service;

import model.Casa;
import model.Jogador;
import model.TipoCasa;

import java.util.ArrayList;

public class EfeitosCasas {

    private final GerenciadorClubes gerenciadorClubes;
    private final SerieB serieB;
    private final Leilao leilao;
    private final EfeitosCartas efeitosCartas;

    // Construtor
    public EfeitosCasas(
            GerenciadorClubes gerenciadorClubes,
            SerieB serieB,
            Leilao leilao,
            EfeitosCartas efeitosCartas) {

        this.gerenciadorClubes = gerenciadorClubes;
        this.serieB = serieB;
        this.leilao = leilao;
        this.efeitosCartas = efeitosCartas;
    }

    // Processa a casa de destino de uma jogada normal
    public String processarCasa(
            Jogador jogador,
            ArrayList<Jogador> jogadores) {

        return aplicarEfeito(jogador, jogadores, true);
    }

    // Identifica e aplica o efeito da casa
    private String aplicarEfeito(
            Jogador jogador,
            ArrayList<Jogador> jogadores,
            boolean permitirCarta) {

        if (jogador.estaEliminado()) {

            return "Jogador eliminado.";
        }

        Casa casa = jogador.getPosicaoAtual();

        if (casa == null) {

            return "Posição inválida.";
        }

        System.out.println("\n===== EFEITO DA CASA =====");

        System.out.println("Jogador: " + jogador.getNome());

        System.out.println("Casa: " + casa.getNome());

        double saldoAnterior = jogador.getSaldo();

        System.out.printf(
                "Saldo anterior: R$ %,.2f%n",
                saldoAnterior);

        String efeito;

        switch (casa.getTipo()) {

            // Casa Início
            case TipoCasa.INICIO:

                System.out.println(
                        "Casa Início.");

                System.out.println(
                        "A regra de patrocínio já foi "
                                + "tratada na movimentação.");

                efeito = "Chegada ao Início.";

                break;

            // Casa de clube
            case TipoCasa.CLUBE:

                gerenciadorClubes.visitarClube(
                        jogador, casa.getClube());

                efeito = "Visita ao clube "
                        + casa.getNome();

                break;

            // Casa Sorte/Revés
            case TipoCasa.SORTE_REVES:

                if (permitirCarta) {

                    boolean houveMovimentacao =
                            efeitosCartas.sortearCarta(
                                    jogador, jogadores);

                    efeito = "Carta de Sorte/Revés aplicada.";

                    // Se a carta movimentou o jogador,
                    // processa a nova casa de destino
                    if (houveMovimentacao
                            && !jogador.estaEliminado()) {

                        System.out.println(
                                "\nProcessando o destino "
                                        + "após a carta.");

                        String efeitoDestino =
                                aplicarEfeito(
                                        jogador,
                                        jogadores,
                                        false);

                        efeito += " " + efeitoDestino;
                    }

                } else {

                    // Impede o sorteio de uma segunda carta
                    System.out.println(
                            "O jogador chegou à casa "
                                    + "Sorte/Revés por uma carta.");

                    System.out.println(
                            "Nenhuma nova carta será sorteada.");

                    efeito = "Sorte/Revés sem novo sorteio.";
                }

                break;

            // Casa Folha Salarial
            case TipoCasa.FOLHA_SALARIAL:

                gerenciadorClubes.processarFolhaSalarial(
                        jogador);

                efeito = "Folha salarial processada.";

                break;

            // Casa Série B
            case TipoCasa.SERIE_B:

                serieB.rebaixar(jogador);

                efeito = "Rebaixamento para a Série B.";

                break;

            // Casa Leilão
            case TipoCasa.LEILAO:

                leilao.realizarLeilao(
                        jogador, jogadores);

                efeito = "Leilão de clubes processado.";

                break;

            // Casa Premiação de Títulos
            case TipoCasa.PREMIACAO_TITULOS:

                gerenciadorClubes.processarPremiacao(
                        jogador);

                efeito = "Premiação de títulos processada.";

                break;

            default:

                System.out.println(
                        "Tipo de casa não reconhecido.");

                efeito = "Nenhum efeito aplicado.";

                break;
        }

        // Remove jogadores falidos da fila da Série B
        for (Jogador participante : jogadores) {

            if (participante.estaEliminado()) {

                serieB.removerEliminado(participante);
            }
        }

        // Complementa a descrição em caso de falência
        if (jogador.estaEliminado()) {

            efeito += " Jogador eliminado por falência.";
        }

        System.out.println("\n===== RESUMO DO EFEITO =====");

        System.out.println("Jogador: " + jogador.getNome());

        System.out.println("Posição final: "
                + jogador.getPosicaoAtual().getNome());

        System.out.println("Efeito: " + efeito);

        System.out.printf(
                "Saldo anterior: R$ %,.2f%n",
                saldoAnterior);

        System.out.printf(
                "Saldo final: R$ %,.2f%n",
                jogador.getSaldo());

        System.out.println("Status: " + jogador.getStatus());

        return efeito;
    }
}

