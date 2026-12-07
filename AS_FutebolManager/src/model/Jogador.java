

package model;

import java.util.ArrayList;

public class Jogador {

    // Atributos do jogador
    private String nome;
    private double saldo;
    private Casa posicaoAtual;
    private final ArrayList<Clube> clubes;

    // Controle e estatísticas da partida
    private int temporadasCompletas;
    private int tentativasSerieB;
    private String status;
    private int voltasPendentes;
    private int rebaixamentos;
    private double totalRecebidoTaxas;
    private int ordemEliminacao;

    // Construtor
    public Jogador(String nome, double saldoInicial) {
        this.nome = nome;
        this.saldo = saldoInicial;
        this.posicaoAtual = null;
        this.clubes = new ArrayList<>();
        this.temporadasCompletas = 0;
        this.tentativasSerieB = 0;
        this.status = StatusJogador.ATIVO;
        this.voltasPendentes = 0;
        this.rebaixamentos = 0;
        this.totalRecebidoTaxas = 0;
        this.ordemEliminacao = 0;
    }

    // Getters e setters
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getSaldo() {
        return saldo;
    }

    public Casa getPosicaoAtual() {
        return posicaoAtual;
    }

    public void setPosicaoAtual(Casa posicaoAtual) {
        this.posicaoAtual = posicaoAtual;
    }

    public ArrayList<Clube> getClubes() {
        return new ArrayList<>(clubes);
    }

    public int getTemporadasCompletas() {
        return temporadasCompletas;
    }

    public int getTentativasSerieB() {
        return tentativasSerieB;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (StatusJogador.ATIVO.equals(status)
                || StatusJogador.SERIE_B.equals(status)
                || StatusJogador.ELIMINADO.equals(status)) {
            this.status = status;
        }
    }

    public int getVoltasPendentes() {
        return voltasPendentes;
    }

    public int getRebaixamentos() {
        return rebaixamentos;
    }

    public double getTotalRecebidoTaxas() {
        return totalRecebidoTaxas;
    }

    public int getOrdemEliminacao() {
        return ordemEliminacao;
    }

    public void setOrdemEliminacao(int ordemEliminacao) {
        this.ordemEliminacao = ordemEliminacao;
    }

    // Adiciona dinheiro ao saldo
    public void receber(double valor) {
        if (Double.isFinite(valor) && valor > 0) {
            saldo = Math.round((saldo + valor)
                    * 100.0) / 100.0;
        }
    }

    // Realiza pagamento sem deixar saldo negativo
    public boolean pagar(double valor) {
        if (Double.isFinite(valor)
                && valor >= 0 && saldo >= valor) {

            saldo = Math.round((saldo - valor)
                    * 100.0) / 100.0;

            return true;
        }

        return false;
    }

    // Adiciona um clube ao patrimônio
    public void adicionarClube(Clube clube) {
        if (clube != null && clube.estaDisponivel()
                && !clubes.contains(clube)) {

            clubes.add(clube);
            clube.setProprietario(this);
        }
    }

    // Remove um clube e devolve ao banco
    public void removerClube(Clube clube) {
        if (clubes.remove(clube)) {
            clube.devolverAoBanco();
        }
    }

    // Registra uma temporada completa
    public void incrementarTemporadas() {
        temporadasCompletas++;
    }

    // Registra tentativa de sair da Série B
    public void incrementarTentativasSerieB() {
        tentativasSerieB++;
    }

    // Zera as tentativas de sair da Série B
    public void zerarTentativasSerieB() {
        tentativasSerieB = 0;
    }

    // Incrementa as voltas pendentes
    public void incrementarVoltasPendentes() {
        voltasPendentes++;
    }

    // Diminui as voltas pendentes
    public void diminuirVoltasPendentes() {
        if (voltasPendentes > 0) {
            voltasPendentes--;
        }
    }

    // Registra um rebaixamento
    public void incrementarRebaixamentos() {
        rebaixamentos++;
    }

    // Registra recebimento de taxa de mando
    public void receberTaxaMando(double valor) {
        if (Double.isFinite(valor) && valor > 0) {

            receber(valor);

            totalRecebidoTaxas =
                    Math.round((totalRecebidoTaxas + valor)
                            * 100.0) / 100.0;
        }
    }

    // Calcula o patrimônio total do jogador
    public double getPatrimonio() {

        if (StatusJogador.ELIMINADO.equals(status)) {
            return 0;
        }

        double patrimonio = saldo;

        for (Clube clube : clubes) {
            patrimonio += clube.getValorAquisicao();
        }

        return Math.round(patrimonio * 100.0) / 100.0;
    }

    // Verifica se o jogador está eliminado
    public boolean estaEliminado() {
        return StatusJogador.ELIMINADO.equals(status);
    }
}


