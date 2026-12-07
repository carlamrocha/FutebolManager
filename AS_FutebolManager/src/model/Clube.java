
package model;

public class Clube {

    // Atributos do clube
    private String nome;
    private double valorAquisicao;
    private double taxaMandoBase;
    private double multiplicador;
    private Jogador proprietario;

    // Construtor
    public Clube(String nome, double valorAquisicao,
                 double taxaMandoBase) {

        this.nome = nome;
        this.valorAquisicao = valorAquisicao;
        this.taxaMandoBase = taxaMandoBase;
        this.multiplicador = 1.0;
        this.proprietario = null;
    }

    // Getters e setters
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getValorAquisicao() {
        return valorAquisicao;
    }

    public void setValorAquisicao(double valorAquisicao) {
        this.valorAquisicao = valorAquisicao;
    }

    public double getTaxaMandoBase() {
        return taxaMandoBase;
    }

    public void setTaxaMandoBase(double taxaMandoBase) {
        this.taxaMandoBase = taxaMandoBase;
    }

    public double getMultiplicador() {
        return multiplicador;
    }

    public Jogador getProprietario() {
        return proprietario;
    }

    public void setProprietario(Jogador proprietario) {
        this.proprietario = proprietario;
    }

    // Verifica se o clube está disponível para compra
    public boolean estaDisponivel() {
        return proprietario == null;
    }

    // Aumenta a valorização até o limite de 2.0
    public void valorizar() {
        multiplicador = Math.min(2.0,
                Math.round((multiplicador + 0.1) * 10.0) / 10.0);
    }

    // Calcula a taxa atual de mando de campo
    public double calcularTaxaMando() {
        return Math.round(taxaMandoBase * multiplicador
                * 100.0) / 100.0;
    }

    // Devolve o clube ao banco
    public void devolverAoBanco() {
        proprietario = null;
        multiplicador = 1.0;
    }
}

