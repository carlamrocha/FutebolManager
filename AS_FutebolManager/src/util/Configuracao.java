
package util;

public class Configuracao {

    // Valores padrão do jogo
    public static final double SALDO_PADRAO = 1000000.0;
    public static final double PATROCINIO_PADRAO = 100000.0;
    public static final int RODADAS_PADRAO = 60;
    public static final int HISTORICO_PADRAO = 10;

    // Limites de jogadores e clubes
    public static final int MIN_JOGADORES = 2;
    public static final int MAX_JOGADORES = 6;
    public static final int MIN_CLUBES = 10;
    public static final int MAX_CLUBES = 40;

    // Atributos configuráveis
    private double saldoInicial;
    private double patrocinio;
    private int limiteRodadas;
    private int limiteHistorico;

    // Construtor
    public Configuracao() {
        restaurarPadrao();
    }

    // Getters e setters
    public double getSaldoInicial() {
        return saldoInicial;
    }

    public void setSaldoInicial(double saldoInicial) {

        if (Double.isFinite(saldoInicial)
                && saldoInicial > 0) {

            this.saldoInicial = saldoInicial;
        }
    }

    public double getPatrocinio() {
        return patrocinio;
    }

    public void setPatrocinio(double patrocinio) {

        if (Double.isFinite(patrocinio)
                && patrocinio > 0) {

            this.patrocinio = patrocinio;
        }
    }

    public int getLimiteRodadas() {
        return limiteRodadas;
    }

    public void setLimiteRodadas(int limiteRodadas) {

        if (limiteRodadas > 0) {
            this.limiteRodadas = limiteRodadas;
        }
    }

    public int getLimiteHistorico() {
        return limiteHistorico;
    }

    public void setLimiteHistorico(int limiteHistorico) {

        if (limiteHistorico > 0) {
            this.limiteHistorico = limiteHistorico;
        }
    }

    // Restaura os valores padrão do jogo
    public void restaurarPadrao() {

        this.saldoInicial = SALDO_PADRAO;
        this.patrocinio = PATROCINIO_PADRAO;
        this.limiteRodadas = RODADAS_PADRAO;
        this.limiteHistorico = HISTORICO_PADRAO;
    }

    // Exibe as configurações atuais
    public void exibirConfiguracoes() {

        System.out.println(
                "\n========== CONFIGURAÇÕES ==========");

        System.out.printf(
                "Saldo inicial: R$ %,.2f%n", saldoInicial);

        System.out.printf(
                "Patrocínio por volta: R$ %,.2f%n", patrocinio);

        System.out.println(
                "Limite de rodadas: " + limiteRodadas);

        System.out.println(
                "Limite do histórico: " + limiteHistorico);

        System.out.println(
                "===================================");
    }
}

