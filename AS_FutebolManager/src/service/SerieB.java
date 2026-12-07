
package service;

import estruturas.Fila;
import estruturas.Tabuleiro;
import model.Casa;
import model.Jogador;
import model.StatusJogador;
import model.TipoCasa;
import util.Dados;

public class SerieB {

    // Fila de implementação própria
    private final Fila<Jogador> filaRebaixados;

    private final Tabuleiro tabuleiro;
    private final Movimentacao movimentacao;

    // Construtor
    public SerieB(Tabuleiro tabuleiro,
                  Movimentacao movimentacao) {

        this.tabuleiro = tabuleiro;
        this.movimentacao = movimentacao;

        this.filaRebaixados = new Fila<>();
    }

    // Retorna a quantidade de jogadores rebaixados
    public int getQuantidadeRebaixados() {

        return filaRebaixados.getTamanho();
    }

    // Verifica se o jogador está na Série B
    public boolean estaRebaixado(Jogador jogador) {

        return StatusJogador.SERIE_B.equals(
                jogador.getStatus());
    }

    // Rebaixa um jogador
    public void rebaixar(Jogador jogador) {

        if (jogador.estaEliminado()
                || estaRebaixado(jogador)) {

            return;
        }

        Casa casaSerieB = tabuleiro.buscarCasaPorTipo(
                TipoCasa.SERIE_B);

        if (casaSerieB == null) {

            System.out.println(
                    "Casa Série B não encontrada.");

            return;
        }

        // Posiciona diretamente na Série B
        // Sem passar pelo Início
        jogador.setPosicaoAtual(casaSerieB);

        jogador.setStatus(StatusJogador.SERIE_B);

        jogador.incrementarRebaixamentos();

        jogador.zerarTentativasSerieB();

        // Insere o jogador no final da fila
        filaRebaixados.enfileirar(jogador);

        System.out.println("\n===== REBAIXAMENTO =====");

        System.out.println("Jogador: " + jogador.getNome());

        System.out.println(
                "O jogador foi rebaixado para a Série B!");

        System.out.println("Posição na fila: "
                + filaRebaixados.buscarPosicao(jogador));

        System.out.println("Total de rebaixamentos: "
                + jogador.getRebaixamentos());

        System.out.println(
                "O jogador mantém seus clubes e "
                        + "continua recebendo taxas de mando.");

        exibirFila();
    }

    // Processa o turno de um jogador rebaixado
    // Retorna true se houve movimentação
    public boolean processarTurno(
            Jogador jogador, Dados dados) {

        if (jogador.estaEliminado()
                || !estaRebaixado(jogador)) {

            return false;
        }

        System.out.println("\n===== TURNO NA SÉRIE B =====");

        System.out.println("Jogador: " + jogador.getNome());

        System.out.println("Tentativa: "
                + (jogador.getTentativasSerieB() + 1)
                + "/3");

        // Dados iguais: sai e avança normalmente
        if (dados.saoIguais()) {

            System.out.println(
                    "O jogador conseguiu dados iguais!");

            liberarJogador(jogador);

            movimentacao.avancar(
                    jogador, dados.getSoma());

            return true;
        }

        // Dados diferentes: registra uma tentativa
        jogador.incrementarTentativasSerieB();

        System.out.println("Dados diferentes.");

        System.out.println("Tentativas realizadas: "
                + jogador.getTentativasSerieB() + "/3");

        // Terceira tentativa sem sucesso
        if (jogador.getTentativasSerieB() >= 3) {

            System.out.println(
                    "Limite de três tentativas atingido.");

            liberarJogador(jogador);

            System.out.println(
                    "O jogador foi liberado, "
                            + "mas não se movimentará neste turno.");

        } else {

            System.out.println(
                    "O jogador permanece na Série B.");

            System.out.println("Tentativas restantes: "
                    + (3 - jogador.getTentativasSerieB()));
        }

        return false;
    }

    // Libera um jogador da Série B
    private void liberarJogador(Jogador jogador) {

        // Remove o jogador da fila de rebaixados
        filaRebaixados.remover(jogador);

        jogador.setStatus(StatusJogador.ATIVO);

        jogador.zerarTentativasSerieB();

        System.out.println("\n===== RETORNO À SÉRIE A =====");

        System.out.println(jogador.getNome()
                + " retornou à Série A!");

        System.out.println("Status: " + jogador.getStatus());

        exibirFila();
    }

    // Remove um jogador eliminado da fila
    public void removerEliminado(Jogador jogador) {

        if (jogador.estaEliminado()
                && filaRebaixados.contem(jogador)) {

            filaRebaixados.remover(jogador);

            System.out.println(jogador.getNome()
                    + " foi removido da fila da Série B "
                    + "por falência.");
        }
    }

    // Exibe a fila sem remover seus elementos
    public void exibirFila() {

        System.out.println("\n===== FILA DA SÉRIE B =====");

        if (filaRebaixados.estaVazia()) {

            System.out.println("Nenhum jogador rebaixado.");

            return;
        }

        int posicao = 1;

        for (Jogador jogador :
                filaRebaixados.listarElementos()) {

            System.out.println(
                    posicao + " - "
                            + jogador.getNome()
                            + " | Tentativas: "
                            + jogador.getTentativasSerieB()
                            + "/3");

            posicao++;
        }

        System.out.println("Total de rebaixados: "
                + filaRebaixados.getTamanho());
    }

    // Limpa a fila para uma nova partida
    public void limpar() {

        filaRebaixados.limpar();
    }
}

