
package model;

public class Casa {

    // Atributos da casa
    private String nome;
    private String tipo;
    private Clube clube;

    // Referências da lista duplamente ligada
    private Casa next;
    private Casa prev;

    // Construtor para casas especiais
    public Casa(String nome, String tipo) {
        this.nome = nome;
        this.tipo = tipo;
        this.clube = null;
        this.next = null;
        this.prev = null;
    }

    // Construtor para casas de clubes
    public Casa(Clube clube) {
        this.nome = clube.getNome();
        this.tipo = TipoCasa.CLUBE;
        this.clube = clube;
        this.next = null;
        this.prev = null;
    }

    // Getters
    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public Clube getClube() {
        return clube;
    }

    public Casa getNext() {
        return next;
    }

    public Casa getPrev() {
        return prev;
    }

    // Define a próxima casa
    public void setNext(Casa next) {
        this.next = next;
    }

    // Define a casa anterior
    public void setPrev(Casa prev) {
        this.prev = prev;
    }

    // Verifica se a casa representa um clube
    public boolean ehClube() {
        return TipoCasa.CLUBE.equals(tipo);
    }

    // Verifica se a casa representa o Início
    public boolean ehInicio() {
        return TipoCasa.INICIO.equals(tipo);
    }
}

