package service;

import model.Jogador;
import model.Clube;

import java.util.ArrayList;

public class RelatorioFinal {

    private final Ranking ranking;

    public RelatorioFinal() {

        this.ranking = new Ranking();
    }

    // Exibe o relatório completo da partida
    public void exibirRelatorio(Partida partida) {

        ArrayList<Jogador> classificados =
                ranking.classificar(partida.getJogadores());

        System.out.println("\n====================================");
        System.out.println("       RELATÓRIO FINAL");
        System.out.println("====================================");

        System.out.println("Motivo do encerramento: "
                + partida.getMotivoEncerramento());

        System.out.println("Rodadas concluídas: "
                + partida.getRodadasConcluidas());

        System.out.println("Total de turnos: "
                + partida.getTotalTurnos());

        // Classificação dos jogadores
        System.out.println("\n===== CLASSIFICAÇÃO FINAL =====");

        int posicao = 1;

        for (Jogador jogador : classificados) {

            System.out.println("\n" + posicao + "º lugar - "
                    + jogador.getNome());

            System.out.println("Status: "
                    + jogador.getStatus());

            System.out.printf("Patrimônio: R$ %,.2f%n",
                    jogador.getPatrimonio());

            System.out.printf("Saldo: R$ %,.2f%n",
                    jogador.getSaldo());

            System.out.println("Temporadas completas: "
                    + jogador.getTemporadasCompletas());

            System.out.println("Quantidade de clubes: "
                    + jogador.getClubes().size());

            System.out.println("Rebaixamentos: "
                    + jogador.getRebaixamentos());

            System.out.printf("Total recebido em taxas: R$ %,.2f%n",
                    jogador.getTotalRecebidoTaxas());

            posicao++;
        }

        // Clube com a maior taxa de mando
        System.out.println("\n===== MAIOR TAXA DE MANDO =====");

        Clube clube = partida.getClubeMaiorTaxa();

        if (clube != null) {

            System.out.println("Clube: " + clube.getNome());

            System.out.printf("Valor: R$ %,.2f%n",
                    partida.getMaiorTaxaCobrada());

        } else {

            System.out.println("Nenhuma taxa de mando registrada.");
        }

        // Jogador que mais recebeu taxas
        System.out.println("\n===== MAIOR ARRECADAÇÃO =====");

        Jogador maiorArrecadador = null;

        for (Jogador jogador : classificados) {

            if (jogador.getTotalRecebidoTaxas() > 0
                    && (maiorArrecadador == null
                    || jogador.getTotalRecebidoTaxas()
                    > maiorArrecadador.getTotalRecebidoTaxas())) {

                maiorArrecadador = jogador;
            }
        }

        if (maiorArrecadador != null) {

            System.out.println("Jogador: "
                    + maiorArrecadador.getNome());

            System.out.printf("Total arrecadado: R$ %,.2f%n",
                    maiorArrecadador.getTotalRecebidoTaxas());

        } else {

            System.out.println("Nenhuma arrecadação registrada.");
        }

        // Histórico final
        partida.getHistorico().exibirHistorico();

        // Identifica o campeão
        Jogador campeao =
                ranking.identificarCampeao(partida.getJogadores());

        System.out.println("\n====================================");
        System.out.println("          CAMPEÃO");
        System.out.println("====================================");

        if (campeao != null) {

            System.out.println("Parabéns, " + campeao.getNome() + "!");

            System.out.printf("Patrimônio final: R$ %,.2f%n",
                    campeao.getPatrimonio());

        } else {

            System.out.println("Nenhum campeão identificado.");
        }

        System.out.println("====================================");
    }
}
