
package estruturas;

import model.Carta;

public class Pilha {

    // Classe interna que representa cada nó da pilha
    private static class No {

        private Carta carta;
        private No proximo;

        public No(Carta carta) {
            this.carta = carta;
            this.proximo = null;
        }
    }

    // Atributos da pilha
    private No topo;
    private int tamanho;

    // Construtor
    public Pilha() {
        this.topo = null;
        this.tamanho = 0;
    }

    // Verifica se a pilha está vazia
    public boolean estaVazia() {
        return topo == null;
    }

    // Retorna a quantidade de cartas
    public int getTamanho() {
        return tamanho;
    }

    // Insere uma carta no topo da pilha
    public void empilhar(Carta carta) {

        No novoNo = new No(carta);

        novoNo.proximo = topo;
        topo = novoNo;

        tamanho++;
    }

    // Remove e retorna a carta do topo
    public Carta desempilhar() {

        if (estaVazia()) {
            return null;
        }

        Carta cartaRemovida = topo.carta;

        topo = topo.proximo;

        tamanho--;

        return cartaRemovida;
    }

    // Consulta a carta do topo sem removê-la
    public Carta consultarTopo() {

        if (estaVazia()) {
            return null;
        }

        return topo.carta;
    }

    // Limpa toda a pilha
    public void limpar() {

        topo = null;
        tamanho = 0;
    }

    // Exibe as cartas sem removê-las
    public void exibirPilha() {

        if (estaVazia()) {
            System.out.println("Pilha vazia.");
            return;
        }

        System.out.println("========== PILHA ==========");
        System.out.println("Quantidade de cartas: " + tamanho);

        No atual = topo;

        while (atual != null) {

            System.out.println(atual.carta);

            atual = atual.proximo;
        }

        System.out.println("===========================");
    }
}

