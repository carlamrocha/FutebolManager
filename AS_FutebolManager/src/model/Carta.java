
package model;

public class Carta {

    // Atributos da carta
    private final int id;
    private final String descricao;
    private final String tipo;
    private final double valor;
    private final int quantidadeCasas;

    // Construtor
    public Carta(int id, String descricao, String tipo,
                 double valor, int quantidadeCasas) {

        this.id = id;
        this.descricao = descricao;
        this.tipo = tipo;
        this.valor = valor;
        this.quantidadeCasas = quantidadeCasas;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    public int getQuantidadeCasas() {
        return quantidadeCasas;
    }

    // Retorna a descrição da carta
    @Override
    public String toString() {
        return "Carta " + id + ": " + descricao;
    }
}

