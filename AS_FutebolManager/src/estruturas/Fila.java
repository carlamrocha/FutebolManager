
package estruturas;

import java.util.ArrayList;

public class Fila<T> {

    // Classe interna que representa cada nó da fila
    private static class No<T> {

        private T elemento;
        private No<T> proximo;

        public No(T elemento) {
            this.elemento = elemento;
            this.proximo = null;
        }
    }

    // Atributos da fila
    private No<T> inicio;
    private No<T> fim;
    private int tamanho;

    // Construtor
    public Fila() {
        this.inicio = null;
        this.fim = null;
        this.tamanho = 0;
    }

    // Verifica se a fila está vazia
    public boolean estaVazia() {
        return inicio == null;
    }

    // Retorna a quantidade de elementos
    public int getTamanho() {
        return tamanho;
    }

    // Insere um elemento no final da fila
    public void enfileirar(T elemento) {

        if (elemento == null) {
            return;
        }

        No<T> novoNo = new No<>(elemento);

        if (estaVazia()) {

            inicio = novoNo;
            fim = novoNo;

        } else {

            fim.proximo = novoNo;
            fim = novoNo;
        }

        tamanho++;
    }

    // Remove e retorna o primeiro elemento
    public T desenfileirar() {

        if (estaVazia()) {
            return null;
        }

        T elementoRemovido = inicio.elemento;

        inicio = inicio.proximo;

        tamanho--;

        // Se a fila ficou vazia
        if (inicio == null) {
            fim = null;
        }

        return elementoRemovido;
    }

    // Consulta o primeiro elemento sem removê-lo
    public T consultarInicio() {

        if (estaVazia()) {
            return null;
        }

        return inicio.elemento;
    }

    // Verifica se determinado elemento está na fila
    public boolean contem(T elemento) {

        No<T> atual = inicio;

        while (atual != null) {

            if (atual.elemento.equals(elemento)) {
                return true;
            }

            atual = atual.proximo;
        }

        return false;
    }

    // Remove um elemento específico da fila
    public boolean remover(T elemento) {

        No<T> atual = inicio;
        No<T> anterior = null;

        while (atual != null) {

            if (atual.elemento.equals(elemento)) {

                if (anterior == null) {

                    inicio = atual.proximo;

                } else {

                    anterior.proximo = atual.proximo;
                }

                if (atual == fim) {
                    fim = anterior;
                }

                tamanho--;

                return true;
            }

            anterior = atual;
            atual = atual.proximo;
        }

        return false;
    }

    // Retorna a posição de um elemento na fila
    public int buscarPosicao(T elemento) {

        No<T> atual = inicio;
        int posicao = 1;

        while (atual != null) {

            if (atual.elemento.equals(elemento)) {
                return posicao;
            }

            atual = atual.proximo;
            posicao++;
        }

        return -1;
    }

    // Retorna uma cópia dos elementos para consulta
    public ArrayList<T> listarElementos() {

        ArrayList<T> elementos = new ArrayList<>();

        No<T> atual = inicio;

        while (atual != null) {

            elementos.add(atual.elemento);

            atual = atual.proximo;
        }

        return elementos;
    }

    // Limpa toda a fila
    public void limpar() {

        inicio = null;
        fim = null;
        tamanho = 0;
    }

    // Exibe os elementos sem removê-los
    public void exibirFila() {

        if (estaVazia()) {
            System.out.println("Fila vazia.");
            return;
        }

        No<T> atual = inicio;
        int posicao = 1;

        while (atual != null) {

            System.out.println(
                    posicao + " - " + atual.elemento);

            atual = atual.proximo;
            posicao++;
        }
    }
}

