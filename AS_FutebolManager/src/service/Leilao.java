
package service;

import estruturas.Fila;
import model.Clube;
import model.Jogador;
import util.Entrada;

import java.util.ArrayList;
import java.util.Random;

public class Leilao {

    private final CadastroClubes cadastroClubes;
    private final GerenciadorClubes gerenciadorClubes;
    private final Entrada entrada;
    private final Random random;

    private boolean modoAutomatico;

    // Construtor
    public Leilao(
            CadastroClubes cadastroClubes,
            GerenciadorClubes gerenciadorClubes,
            Entrada entrada) {

        this.cadastroClubes = cadastroClubes;
        this.gerenciadorClubes = gerenciadorClubes;
        this.entrada = entrada;

        this.random = new Random();

        this.modoAutomatico = false;
    }

    // Define a semente para reproduzir os sorteios
    public void definirSeed(long seed) {

        random.setSeed(seed);
    }

    // Ativa ou desativa o modo automático
    public void setModoAutomatico(boolean modoAutomatico) {

        this.modoAutomatico = modoAutomatico;
    }

    public boolean isModoAutomatico() {
        return modoAutomatico;
    }

    // Arredonda valores monetários
    private double arredondar(double valor) {

        return Math.round(valor * 100.0) / 100.0;
    }

    // Sorteia um clube sem proprietário
    private Clube sortearClube() {

        ArrayList<Clube> disponiveis =
                cadastroClubes.getClubesDisponiveis();

        if (disponiveis.isEmpty()) {
            return null;
        }

        int indice = random.nextInt(disponiveis.size());

        return disponiveis.get(indice);
    }

    // Organiza a fila de participantes do leilão
    private Fila<Jogador> montarFilaParticipantes(
            Jogador jogadorAtual,
            ArrayList<Jogador> jogadores) {

        Fila<Jogador> participantes = new Fila<>();

        int posicaoAtual = jogadores.indexOf(jogadorAtual);

        if (posicaoAtual == -1) {
            return participantes;
        }

        // Começa pelo próximo jogador
        // O jogador atual será o último
        for (int i = 1; i <= jogadores.size(); i++) {

            int indice =
                    (posicaoAtual + i) % jogadores.size();

            Jogador jogador = jogadores.get(indice);

            if (!jogador.estaEliminado()) {

                participantes.enfileirar(jogador);
            }
        }

        return participantes;
    }

    // Executa o leilão
    public void realizarLeilao(
            Jogador jogadorAtual,
            ArrayList<Jogador> jogadores) {

        if (jogadorAtual.estaEliminado()) {
            return;
        }

        System.out.println("\n===== LEILÃO DE CLUBES =====");

        System.out.println("Leilão iniciado por: "
                + jogadorAtual.getNome());

        Clube clube = sortearClube();

        if (clube == null) {

            System.out.println(
                    "Não existem clubes disponíveis.");

            System.out.println(
                    "O leilão não será realizado.");

            return;
        }

        double lanceMinimo = Math.ceil(
                clube.getValorAquisicao() * 0.50 * 100.0)
                / 100.0;

        System.out.println("Clube sorteado: "
                + clube.getNome());

        System.out.printf(
                "Valor original: R$ %,.2f%n",
                clube.getValorAquisicao());

        System.out.printf(
                "Lance mínimo: R$ %,.2f%n",
                lanceMinimo);

        Fila<Jogador> participantes =
                montarFilaParticipantes(
                        jogadorAtual, jogadores);

        exibirParticipantes(participantes);

        double maiorOferta = 0;

        Jogador vencedor = null;

        // Cada participante realiza apenas uma oferta
        while (!participantes.estaVazia()) {

            Jogador participante =
                    participantes.desenfileirar();

            double oferta = solicitarOferta(
                    participante,
                    clube,
                    lanceMinimo,
                    maiorOferta);

            if (oferta > maiorOferta) {

                maiorOferta = oferta;
                vencedor = participante;

                System.out.printf(
                        "Nova maior oferta: R$ %,.2f%n",
                        maiorOferta);

                System.out.println("Líder do leilão: "
                        + vencedor.getNome());
            }
        }

        // Verifica se houve alguma oferta válida
        if (vencedor == null) {

            System.out.println(
                    "\n===== LEILÃO ENCERRADO =====");

            System.out.println(
                    "Nenhuma oferta válida foi realizada.");

            System.out.println(clube.getNome()
                    + " permanece sem proprietário.");

            return;
        }

        // Realiza a compra pelo valor ofertado
        boolean comprado = gerenciadorClubes.comprarClube(
                vencedor, clube, maiorOferta);

        if (comprado) {

            System.out.println(
                    "\n===== RESULTADO DO LEILÃO =====");

            System.out.println("Clube: "
                    + clube.getNome());

            System.out.println("Vencedor: "
                    + vencedor.getNome());

            System.out.printf(
                    "Valor da oferta vencedora: R$ %,.2f%n",
                    maiorOferta);

            System.out.printf(
                    "Valor original preservado: R$ %,.2f%n",
                    clube.getValorAquisicao());

            System.out.printf(
                    "Multiplicador preservado: %.1f%n",
                    clube.getMultiplicador());

        } else {

            System.out.println(
                    "Não foi possível concluir a aquisição.");
        }
    }

    // Solicita a oferta de um participante
    private double solicitarOferta(
            Jogador jogador,
            Clube clube,
            double lanceMinimo,
            double maiorOferta) {

        System.out.println("\n----- VEZ DE OFERTAR -----");

        System.out.println("Jogador: "
                + jogador.getNome());

        System.out.printf(
                "Saldo disponível: R$ %,.2f%n",
                jogador.getSaldo());

        System.out.printf(
                "Lance mínimo: R$ %,.2f%n",
                lanceMinimo);

        System.out.printf(
                "Maior oferta atual: R$ %,.2f%n",
                maiorOferta);

        // Verifica se o jogador possui saldo suficiente
        if (jogador.getSaldo() < lanceMinimo
                || jogador.getSaldo() <= maiorOferta) {

            System.out.println(
                    "Saldo insuficiente para ofertar.");

            return 0;
        }

        double oferta;

        // Modo automático: oferta de 70% do valor original
        if (modoAutomatico) {

            oferta = arredondar(
                    clube.getValorAquisicao() * 0.70);

            if (ofertaValida(
                    jogador, oferta,
                    lanceMinimo, maiorOferta)) {

                System.out.printf(
                        "Oferta automática: R$ %,.2f%n",
                        oferta);

                return oferta;
            }

            System.out.println(
                    "Modo automático: jogador passou.");

            return 0;
        }

        // Modo manual
        boolean desejaOfertar = entrada.confirmar(
                "Deseja realizar uma oferta?");

        if (!desejaOfertar) {

            System.out.println("O jogador passou.");

            return 0;
        }

        // Valida a oferta antes de aceitá-la
        while (true) {

            oferta = arredondar(
                    entrada.lerDouble(
                            "Informe sua oferta ou 0 para passar: R$ "));

            if (oferta == 0) {

                System.out.println("O jogador passou.");

                return 0;
            }

            if (oferta < lanceMinimo) {

                System.out.println(
                        "A oferta deve atingir o lance mínimo.");

            } else if (oferta <= maiorOferta) {

                System.out.println(
                        "A oferta deve superar a maior atual.");

            } else if (oferta > jogador.getSaldo()) {

                System.out.println(
                        "A oferta não pode ultrapassar o saldo.");

            } else {

                System.out.println("Oferta registrada!");

                return oferta;
            }
        }
    }

    // Verifica se uma oferta é válida
    private boolean ofertaValida(
            Jogador jogador,
            double oferta,
            double lanceMinimo,
            double maiorOferta) {

        return Double.isFinite(oferta)
                && oferta >= lanceMinimo
                && oferta > maiorOferta
                && oferta <= jogador.getSaldo();
    }

    // Exibe a ordem dos participantes
    private void exibirParticipantes(
            Fila<Jogador> participantes) {

        System.out.println(
                "\n===== ORDEM DOS PARTICIPANTES =====");

        int posicao = 1;

        for (Jogador jogador :
                participantes.listarElementos()) {

            System.out.println(
                    posicao + " - " + jogador.getNome());

            posicao++;
        }
    }
}

