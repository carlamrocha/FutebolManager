
package estruturas;

import model.Carta;
import model.TipoCarta;

import java.util.Random;

public class Baralho {

    // Pilhas implementadas manualmente
    private final Pilha baralho;
    private final Pilha descarte;

    // Gerador de números aleatórios
    private final Random random;

    // Construtor
    public Baralho() {

        this(new Random());
    }

    // Construtor para permitir uma semente de teste
    public Baralho(Random random) {

        this.baralho = new Pilha();
        this.descarte = new Pilha();
        this.random = random;

        inicializarBaralho();
    }

    // Cria as 12 cartas do jogo
    public void inicializarBaralho() {

        baralho.limpar();
        descarte.limpar();

        Carta[] cartas = {

                // Cartas de Sorte

                new Carta(1,
                        "Receba R$ 50.000.",
                        TipoCarta.RECEBER, 50000, 0),

                new Carta(2,
                        "Avance 3 casas.",
                        TipoCarta.AVANCAR, 0, 3),

                new Carta(3,
                        "Avance até a casa Início.",
                        TipoCarta.IR_INICIO, 0, 0),

                new Carta(4,
                        "Receba R$ 10.000 de cada adversário.",
                        TipoCarta.RECEBER_DE_TODOS, 10000, 0),

                new Carta(5,
                        "Receba R$ 75.000.",
                        TipoCarta.RECEBER, 75000, 0),

                new Carta(6,
                        "Receba R$ 30.000.",
                        TipoCarta.RECEBER, 30000, 0),

                // Cartas de Revés

                new Carta(7,
                        "Pague R$ 30.000.",
                        TipoCarta.PAGAR, 30000, 0),

                new Carta(8,
                        "Pague R$ 10.000 a cada adversário.",
                        TipoCarta.PAGAR_A_TODOS, 10000, 0),

                new Carta(9,
                        "Vá diretamente para a Série B.",
                        TipoCarta.IR_SERIE_B, 0, 0),

                new Carta(10,
                        "Retroceda 3 casas.",
                        TipoCarta.RETROCEDER, 0, 3),

                new Carta(11,
                        "Pague R$ 40.000.",
                        TipoCarta.PAGAR, 40000, 0),

                new Carta(12,
                        "Perca 5% do seu patrimônio.",
                        TipoCarta.PERDER_PERCENTUAL, 0.05, 0)
        };

        embaralhar(cartas);

        // Coloca as cartas na pilha
        for (Carta carta : cartas) {
            baralho.empilhar(carta);
        }
    }

    // Algoritmo manual de embaralhamento Fisher-Yates
    private void embaralhar(Carta[] cartas) {

        for (int i = cartas.length - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            Carta auxiliar = cartas[i];
            cartas[i] = cartas[j];
            cartas[j] = auxiliar;
        }
    }

    // Retira uma carta do topo do baralho
    public Carta comprarCarta() {

        if (baralho.estaVazia()) {
            reabastecerBaralho();
        }

        return baralho.desempilhar();
    }

    // Coloca uma carta utilizada na pilha de descarte
    public void descartarCarta(Carta carta) {

        if (carta != null) {
            descarte.empilhar(carta);
        }
    }

    // Reembaralha as cartas descartadas
    private void reabastecerBaralho() {

        if (descarte.estaVazia()) {
            return;
        }

        Carta[] cartas = new Carta[descarte.getTamanho()];

        // Retira todas as cartas do descarte
        for (int i = 0; i < cartas.length; i++) {
            cartas[i] = descarte.desempilhar();
        }

        embaralhar(cartas);

        // Devolve as cartas ao baralho
        for (Carta carta : cartas) {
            baralho.empilhar(carta);
        }

        System.out.println(
                "Baralho reembaralhado com as cartas descartadas.");
    }

    // Permite escolher a próxima carta no modo de teste
    public boolean definirCartaTopo(int id) {

        if (baralho.estaVazia()) {
            reabastecerBaralho();
        }

        Pilha auxiliar = new Pilha();
        Carta escolhida = null;

        // Procura a carta pelo ID
        while (!baralho.estaVazia()) {

            Carta carta = baralho.desempilhar();

            if (carta.getId() == id) {

                escolhida = carta;
                break;

            } else {

                auxiliar.empilhar(carta);
            }
        }

        // Restaura as demais cartas
        while (!auxiliar.estaVazia()) {
            baralho.empilhar(auxiliar.desempilhar());
        }

        // Coloca a carta escolhida no topo
        if (escolhida != null) {

            baralho.empilhar(escolhida);

            return true;
        }

        return false;
    }

    // Retorna a quantidade de cartas disponíveis
    public int getQuantidadeDisponiveis() {
        return baralho.getTamanho();
    }

    // Retorna a quantidade de cartas descartadas
    public int getQuantidadeDescartadas() {
        return descarte.getTamanho();
    }

    // Exibe as cartas disponíveis
    public void exibirBaralho() {
        baralho.exibirPilha();
    }

    // Exibe as cartas descartadas
    public void exibirDescarte() {
        descarte.exibirPilha();
    }
}

