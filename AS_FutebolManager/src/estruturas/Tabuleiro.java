
package estruturas;

import model.Casa;
import model.Clube;
import model.TipoCasa;

import java.util.ArrayList;

public class Tabuleiro {

    // Atributos da lista duplamente ligada circular
    private Casa inicio;
    private Casa fim;
    private int tamanho;

    // Construtor
    public Tabuleiro() {
        this.inicio = null;
        this.fim = null;
        this.tamanho = 0;
    }

    // Getters
    public Casa getInicio() {
        return inicio;
    }

    public Casa getFim() {
        return fim;
    }

    public int getTamanho() {
        return tamanho;
    }

    // Verifica se o tabuleiro está vazio
    public boolean estaVazio() {
        return inicio == null;
    }

    // Insere uma casa no final da lista circular
    public void adicionarCasa(Casa novaCasa) {

        if (estaVazio()) {

            inicio = novaCasa;
            fim = novaCasa;

            novaCasa.setNext(novaCasa);
            novaCasa.setPrev(novaCasa);

        } else {

            novaCasa.setPrev(fim);
            novaCasa.setNext(inicio);

            fim.setNext(novaCasa);
            inicio.setPrev(novaCasa);

            fim = novaCasa;
        }

        tamanho++;
    }

    // Limpa o tabuleiro
    public void limpar() {
        inicio = null;
        fim = null;
        tamanho = 0;
    }

    // Monta o tabuleiro conforme as regras do jogo
    public void montarTabuleiro(ArrayList<Clube> clubes) {

        limpar();

        // Casas especiais na ordem exigida
        Casa[] especiais = {
                new Casa("Início", TipoCasa.INICIO),
                new Casa("Sorte/Revés", TipoCasa.SORTE_REVES),
                new Casa("Folha Salarial", TipoCasa.FOLHA_SALARIAL),
                new Casa("Série B", TipoCasa.SERIE_B),
                new Casa("Leilão", TipoCasa.LEILAO),
                new Casa("Premiação de Títulos",
                        TipoCasa.PREMIACAO_TITULOS)
        };

        int E = especiais.length;
        int N = clubes.size();
        int T = N + E;

        // Vetor auxiliar utilizado apenas na montagem
        Casa[] posicoes = new Casa[T];

        // Distribui uniformemente as casas especiais
        for (int k = 0; k < E; k++) {

            int posicao = (int) Math.round(
                    (double) k * T / E);

            posicoes[posicao] = especiais[k];
        }

        // Preenche as posições livres com os clubes
        int indiceClube = 0;

        for (int i = 0; i < T; i++) {

            if (posicoes[i] == null) {

                posicoes[i] = new Casa(
                        clubes.get(indiceClube));

                indiceClube++;
            }
        }

        // Insere as casas na lista circular
        for (Casa casa : posicoes) {
            adicionarCasa(casa);
        }
    }

    // Busca uma casa pelo seu tipo
    public Casa buscarCasaPorTipo(String tipo) {

        if (estaVazio()) {
            return null;
        }

        Casa atual = inicio;

        do {

            if (tipo.equals(atual.getTipo())) {
                return atual;
            }

            atual = atual.getNext();

        } while (atual != inicio);

        return null;
    }

    // Exibe todas as casas do tabuleiro
    public void exibirTabuleiro() {

        if (estaVazio()) {
            System.out.println("Tabuleiro vazio.");
            return;
        }

        System.out.println("\n========== TABULEIRO ==========");
        System.out.println("Total de casas: " + tamanho);

        Casa atual = inicio;
        int numero = 0;

        do {

            System.out.println(
                    "[" + numero + "] "
                            + atual.getNome());

            atual = atual.getNext();
            numero++;

        } while (atual != inicio);

        // Evidencia a ligação circular
        System.out.println("\nLigação circular:");

        System.out.println(
                "Última casa: " + fim.getNome()
                        + " -> next -> "
                        + fim.getNext().getNome());

        System.out.println(
                "Primeira casa: " + inicio.getNome()
                        + " -> prev -> "
                        + inicio.getPrev().getNome());

        System.out.println("===============================");
    }
}

