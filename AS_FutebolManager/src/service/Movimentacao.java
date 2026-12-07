
package service;

import estruturas.Tabuleiro;
import model.Casa;
import model.Jogador;
import util.Configuracao;

import java.util.ArrayList;

public class Movimentacao {

    private final Tabuleiro tabuleiro;
    private final Configuracao configuracao;

    // Construtor
    public Movimentacao(Tabuleiro tabuleiro,
                        Configuracao configuracao) {

        this.tabuleiro = tabuleiro;
        this.configuracao = configuracao;
    }

    // Posiciona todos os jogadores na casa Início
    public void posicionarJogadores(
            ArrayList<Jogador> jogadores) {

        for (Jogador jogador : jogadores) {

            jogador.setPosicaoAtual(tabuleiro.getInicio());
        }
    }

    // Avança o jogador utilizando o ponteiro next
    public void avancar(Jogador jogador, int quantidade) {

        if (jogador.estaEliminado()
                || jogador.getPosicaoAtual() == null
                || quantidade <= 0) {

            return;
        }

        System.out.println("\n===== MOVIMENTAÇÃO =====");

        System.out.println("Jogador: " + jogador.getNome());

        System.out.println("Avançando " + quantidade
                + " casas.");

        System.out.println("Origem: "
                + jogador.getPosicaoAtual().getNome());

        for (int i = 0; i < quantidade; i++) {

            Casa proxima = jogador.getPosicaoAtual().getNext();

            jogador.setPosicaoAtual(proxima);

            System.out.println("-> " + proxima.getNome());

            // Verifica a passagem pelo Início
            if (proxima.ehInicio()) {

                processarPassagemInicio(jogador);
            }
        }

        System.out.println("Destino: "
                + jogador.getPosicaoAtual().getNome());
    }

    // Retrocede utilizando o ponteiro prev
    public void retroceder(Jogador jogador, int quantidade) {

        if (jogador.estaEliminado()
                || jogador.getPosicaoAtual() == null
                || quantidade <= 0) {

            return;
        }

        System.out.println("\n===== RETROCESSO =====");

        System.out.println("Jogador: " + jogador.getNome());

        System.out.println("Retrocedendo " + quantidade
                + " casas.");

        System.out.println("Origem: "
                + jogador.getPosicaoAtual().getNome());

        for (int i = 0; i < quantidade; i++) {

            Casa atual = jogador.getPosicaoAtual();

            // Ao sair do Início para trás,
            // registra uma volta pendente
            if (atual.ehInicio()) {

                jogador.incrementarVoltasPendentes();

                System.out.println(
                        "Cruzou o Início para trás.");

                System.out.println(
                        "Nenhum patrocínio será recebido.");

                System.out.println("Voltas pendentes: "
                        + jogador.getVoltasPendentes());
            }

            Casa anterior = atual.getPrev();

            jogador.setPosicaoAtual(anterior);

            System.out.println("<- " + anterior.getNome());
        }

        System.out.println("Destino: "
                + jogador.getPosicaoAtual().getNome());

        System.out.println(
                "Retrocessos não concedem patrocínio.");
    }

    // Processa a chegada ao Início no sentido horário
    private void processarPassagemInicio(Jogador jogador) {

        System.out.println("\n===== PASSAGEM PELO INÍCIO =====");

        // Verifica se existe alguma volta pendente
        if (jogador.getVoltasPendentes() > 0) {

            jogador.diminuirVoltasPendentes();

            System.out.println(
                    "Reposição de volta pendente.");

            System.out.println(
                    "Nenhum patrocínio será recebido.");

            System.out.println("Voltas pendentes restantes: "
                    + jogador.getVoltasPendentes());

        } else {

            double saldoAnterior = jogador.getSaldo();

            double patrocinio = configuracao.getPatrocinio();

            jogador.receber(patrocinio);

            jogador.incrementarTemporadas();

            System.out.printf(
                    "Saldo anterior: R$ %,.2f%n",
                    saldoAnterior);

            System.out.printf(
                    "Patrocínio recebido: R$ %,.2f%n",
                    patrocinio);

            System.out.printf(
                    "Saldo atualizado: R$ %,.2f%n",
                    jogador.getSaldo());

            System.out.println("Temporadas completas: "
                    + jogador.getTemporadasCompletas());
        }
    }

    // Avança até o Início, utilizado por carta
    // de Sorte/Revés
    public void avancarAteInicio(Jogador jogador) {

        if (jogador.estaEliminado()
                || jogador.getPosicaoAtual() == null) {

            return;
        }

        do {

            avancar(jogador, 1);

        } while (!jogador.getPosicaoAtual().ehInicio());
    }
}
