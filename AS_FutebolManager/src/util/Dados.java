
package util;

import java.util.Random;

public class Dados {

    private final Random random;

    private int dado1;
    private int dado2;

    private boolean modoManual;

    // Construtor padrão
    public Dados() {

        this.random = new Random();

        this.dado1 = 0;
        this.dado2 = 0;

        this.modoManual = false;
    }

    // Define uma semente para reproduzir os testes
    public void definirSeed(long seed) {

        random.setSeed(seed);
    }

    // Retorna o valor do primeiro dado
    public int getDado1() {
        return dado1;
    }

    // Retorna o valor do segundo dado
    public int getDado2() {
        return dado2;
    }

    // Retorna a soma dos dois dados
    public int getSoma() {
        return dado1 + dado2;
    }

    // Verifica se os dados possuem valores iguais
    public boolean saoIguais() {

        return dado1 > 0 && dado1 == dado2;
    }

    // Verifica se o modo manual está ativo
    public boolean isModoManual() {
        return modoManual;
    }

    // Ativa ou desativa o modo manual
    public void setModoManual(boolean modoManual) {

        this.modoManual = modoManual;
    }

    // Realiza o lançamento dos dados
    public void lancar(Entrada entrada) {

        if (modoManual) {

            System.out.println("\n===== LANÇAMENTO MANUAL =====");

            dado1 = entrada.lerInteiro(
                    "Informe o primeiro dado: ", 1, 6);

            dado2 = entrada.lerInteiro(
                    "Informe o segundo dado: ", 1, 6);

        } else {

            dado1 = random.nextInt(6) + 1;
            dado2 = random.nextInt(6) + 1;
        }

        exibirResultado();
    }

    // Exibe o resultado do lançamento
    public void exibirResultado() {

        System.out.println("\n===== RESULTADO DOS DADOS =====");

        System.out.println("Dado 1: " + dado1);
        System.out.println("Dado 2: " + dado2);
        System.out.println("Total: " + getSoma());

        if (saoIguais()) {

            System.out.println("Dados iguais!");
        }
    }
}

