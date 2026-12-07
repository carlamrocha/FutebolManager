
package service;

import model.Clube;
import model.Jogador;
import util.Configuracao;
import util.Entrada;

public class GerenciadorClubes {

    private final Financeiro financeiro;
    private final Entrada entrada;
    private final Configuracao configuracao;

    private boolean modoAutomatico;

    // Estatísticas para o relatório final
    private Clube clubeMaiorTaxa;
    private double maiorTaxaCobrada;

    // Construtor
    public GerenciadorClubes(
            Financeiro financeiro,
            Entrada entrada,
            Configuracao configuracao) {

        this.financeiro = financeiro;
        this.entrada = entrada;
        this.configuracao = configuracao;

        this.modoAutomatico = false;

        this.clubeMaiorTaxa = null;
        this.maiorTaxaCobrada = 0;
    }

    // Ativa ou desativa o modo automático
    public void setModoAutomatico(boolean modoAutomatico) {

        this.modoAutomatico = modoAutomatico;
    }

    public boolean isModoAutomatico() {
        return modoAutomatico;
    }

    // Retorna o clube com a maior taxa cobrada
    public Clube getClubeMaiorTaxa() {
        return clubeMaiorTaxa;
    }

    // Retorna o valor da maior taxa cobrada
    public double getMaiorTaxaCobrada() {
        return maiorTaxaCobrada;
    }

    // Arredonda valores monetários
    private double arredondar(double valor) {

        return Math.round(valor * 100.0) / 100.0;
    }

    // Processa a chegada de um jogador a um clube
    public void visitarClube(Jogador jogador, Clube clube) {

        if (jogador.estaEliminado() || clube == null) {
            return;
        }

        System.out.println("\n===== VISITA AO CLUBE =====");

        System.out.println("Jogador: " + jogador.getNome());
        System.out.println("Clube: " + clube.getNome());

        // Clube sem proprietário
        if (clube.estaDisponivel()) {

            System.out.println("Proprietário: Banco");

            boolean comprado = oferecerCompra(jogador, clube);

            // Se não comprar, o clube valoriza
            if (!comprado) {

                valorizarClube(clube);
            }

            // Clube pertence ao próprio jogador
        } else if (clube.getProprietario() == jogador) {

            System.out.println(
                    "Este clube pertence ao próprio jogador.");

            System.out.println(
                    "Nenhuma taxa será cobrada.");

            // Clube pertence a outro jogador
        } else {

            // Valoriza antes de calcular a taxa
            valorizarClube(clube);

            cobrarTaxaMando(jogador, clube);
        }
    }

    // Oferece a compra de um clube disponível
    private boolean oferecerCompra(
            Jogador jogador, Clube clube) {

        double valor = arredondar(
                clube.getValorAquisicao());

        System.out.printf(
                "Valor de aquisição: R$ %,.2f%n", valor);

        System.out.printf(
                "Saldo disponível: R$ %,.2f%n",
                jogador.getSaldo());

        // Compra não permite venda forçada
        if (jogador.getSaldo() < valor) {

            System.out.println(
                    "Saldo insuficiente para comprar o clube.");

            return false;
        }

        boolean desejaComprar;

        if (modoAutomatico) {

            double reservaMinima =
                    configuracao.getSaldoInicial() * 0.10;

            desejaComprar =
                    jogador.getSaldo() - valor > reservaMinima;

            if (desejaComprar) {

                System.out.println(
                        "Modo automático: compra aprovada.");

            } else {

                System.out.println(
                        "Modo automático: compra recusada.");
            }

        } else {

            desejaComprar = entrada.confirmar(
                    "Deseja comprar " + clube.getNome() + "?");
        }

        if (desejaComprar) {

            return comprarClube(jogador, clube, valor);
        }

        System.out.println(
                "O clube permanece disponível.");

        return false;
    }

    // Realiza a aquisição de um clube
    // Também poderá ser utilizado pelo leilão
    public boolean comprarClube(
            Jogador jogador, Clube clube, double valor) {

        if (jogador.estaEliminado()
                || clube == null
                || !clube.estaDisponivel()
                || !Double.isFinite(valor)
                || valor <= 0) {

            return false;
        }

        valor = arredondar(valor);

        if (valor <= 0 || jogador.getSaldo() < valor) {

            System.out.println(
                    "Saldo insuficiente para aquisição.");

            return false;
        }

        double saldoAnterior = jogador.getSaldo();

        if (!jogador.pagar(valor)) {
            return false;
        }

        // Adiciona o clube e define seu proprietário
        jogador.adicionarClube(clube);

        System.out.println("\n===== COMPRA REALIZADA =====");

        System.out.println("Clube: " + clube.getNome());

        System.out.println("Novo proprietário: "
                + jogador.getNome());

        System.out.printf(
                "Saldo anterior: R$ %,.2f%n",
                saldoAnterior);

        System.out.printf(
                "Valor pago: R$ %,.2f%n", valor);

        System.out.printf(
                "Saldo atualizado: R$ %,.2f%n",
                jogador.getSaldo());

        System.out.println("Total de clubes adquiridos: "
                + jogador.getClubes().size());

        return true;
    }

    // Aplica a valorização do clube
    private void valorizarClube(Clube clube) {

        double multiplicadorAnterior =
                clube.getMultiplicador();

        clube.valorizar();

        System.out.println("\n===== VALORIZAÇÃO =====");

        System.out.printf(
                "Multiplicador anterior: %.1f%n",
                multiplicadorAnterior);

        System.out.printf(
                "Multiplicador atual: %.1f%n",
                clube.getMultiplicador());

        System.out.printf(
                "Taxa de mando atual: R$ %,.2f%n",
                clube.calcularTaxaMando());
    }

    // Cobra a taxa de mando de campo
    private void cobrarTaxaMando(
            Jogador visitante, Clube clube) {

        Jogador proprietario = clube.getProprietario();

        double taxa = clube.calcularTaxaMando();

        System.out.println("\n===== TAXA DE MANDO =====");

        System.out.println("Clube: " + clube.getNome());

        System.out.println("Visitante: "
                + visitante.getNome());

        System.out.println("Proprietário: "
                + proprietario.getNome());

        System.out.printf(
                "Taxa base: R$ %,.2f%n",
                clube.getTaxaMandoBase());

        System.out.printf(
                "Multiplicador: %.1f%n",
                clube.getMultiplicador());

        System.out.printf(
                "Taxa calculada: R$ %,.2f%n", taxa);

        // Realiza o pagamento, incluindo venda
        // forçada ou falência, se necessário
        double valorPago = financeiro.pagarTaxaMando(
                visitante, proprietario, taxa);

        // Atualiza a estatística da maior taxa
        // efetivamente paga durante a partida
        if (valorPago > maiorTaxaCobrada) {

            maiorTaxaCobrada = valorPago;
            clubeMaiorTaxa = clube;
        }
    }

    // Calcula a soma dos valores originais dos clubes
    private double calcularValorClubes(Jogador jogador) {

        double total = 0;

        for (Clube clube : jogador.getClubes()) {

            total += clube.getValorAquisicao();
        }

        return arredondar(total);
    }

    // Processa a folha salarial
    public void processarFolhaSalarial(Jogador jogador) {

        if (jogador.estaEliminado()) {
            return;
        }

        System.out.println("\n===== FOLHA SALARIAL =====");

        System.out.println("Jogador: " + jogador.getNome());

        if (jogador.getClubes().isEmpty()) {

            System.out.println(
                    "O jogador não possui clubes.");

            System.out.println(
                    "Nenhum pagamento será necessário.");

            return;
        }

        double valorTotal = calcularValorClubes(jogador);

        double folhaSalarial = arredondar(valorTotal * 0.01);

        System.out.printf(
                "Valor original dos clubes: R$ %,.2f%n",
                valorTotal);

        System.out.println("Percentual da folha: 1%");

        System.out.printf(
                "Total a pagar: R$ %,.2f%n",
                folhaSalarial);

        financeiro.pagarAoBanco(
                jogador, folhaSalarial, "Folha salarial");
    }

    // Processa a premiação de títulos
    public void processarPremiacao(Jogador jogador) {

        if (jogador.estaEliminado()) {
            return;
        }

        System.out.println("\n===== PREMIAÇÃO DE TÍTULOS =====");

        System.out.println("Jogador: " + jogador.getNome());

        if (jogador.getClubes().isEmpty()) {

            System.out.println(
                    "O jogador não possui clubes.");

            System.out.println(
                    "Nenhuma premiação será recebida.");

            return;
        }

        double valorTotal = calcularValorClubes(jogador);

        double premiacao = arredondar(valorTotal * 0.02);

        System.out.printf(
                "Valor original dos clubes: R$ %,.2f%n",
                valorTotal);

        System.out.println("Percentual da premiação: 2%");

        financeiro.receberDoBanco(
                jogador, premiacao, "Premiação de títulos");
    }
}

