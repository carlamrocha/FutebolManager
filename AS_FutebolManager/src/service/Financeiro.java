
package service;

import model.Clube;
import model.Jogador;
import model.StatusJogador;

public class Financeiro {

    // Controla a ordem de eliminação dos jogadores
    private int totalEliminados;

    // Construtor
    public Financeiro() {

        this.totalEliminados = 0;
    }

    public int getTotalEliminados() {
        return totalEliminados;
    }

    // Arredonda valores para duas casas decimais
    private double arredondar(double valor) {

        return Math.round(valor * 100.0) / 100.0;
    }

    // Recebimento de dinheiro do banco
    public void receberDoBanco(Jogador jogador,
                               double valor,
                               String motivo) {

        if (jogador.estaEliminado()
                || !Double.isFinite(valor)
                || valor <= 0) {

            return;
        }

        valor = arredondar(valor);

        double saldoAnterior = jogador.getSaldo();

        jogador.receber(valor);

        System.out.println("\n===== RECEBIMENTO =====");

        System.out.println("Jogador: " + jogador.getNome());
        System.out.println("Motivo: " + motivo);

        System.out.printf(
                "Saldo anterior: R$ %,.2f%n", saldoAnterior);

        System.out.printf(
                "Valor recebido: R$ %,.2f%n", valor);

        System.out.printf(
                "Saldo atualizado: R$ %,.2f%n",
                jogador.getSaldo());
    }

    // Pagamento de uma dívida ao banco
    public double pagarAoBanco(Jogador jogador,
                               double valor,
                               String motivo) {

        return realizarPagamento(
                jogador, null, valor, motivo, false);
    }

    // Pagamento de uma dívida entre jogadores
    public double pagarAoJogador(Jogador devedor,
                                 Jogador credor,
                                 double valor,
                                 String motivo) {

        return realizarPagamento(
                devedor, credor, valor, motivo, false);
    }

    // Pagamento específico da taxa de mando
    public double pagarTaxaMando(Jogador visitante,
                                 Jogador proprietario,
                                 double valor) {

        return realizarPagamento(
                visitante,
                proprietario,
                valor,
                "Taxa de mando de campo",
                true);
    }

    // Método central de pagamentos
    private double realizarPagamento(
            Jogador devedor,
            Jogador credor,
            double valor,
            String motivo,
            boolean taxaMando) {

        if (devedor.estaEliminado()
                || !Double.isFinite(valor)
                || valor <= 0
                || devedor == credor) {

            return 0;
        }

        if (credor != null && credor.estaEliminado()) {

            return 0;
        }

        valor = arredondar(valor);

        System.out.println("\n===== PAGAMENTO =====");

        System.out.println("Devedor: " + devedor.getNome());

        if (credor == null) {

            System.out.println("Credor: Banco");

        } else {

            System.out.println(
                    "Credor: " + credor.getNome());

            System.out.printf(
                    "Saldo anterior do credor: R$ %,.2f%n",
                    credor.getSaldo());
        }

        System.out.println("Motivo: " + motivo);

        System.out.printf(
                "Valor da dívida: R$ %,.2f%n", valor);

        System.out.printf(
                "Saldo anterior do devedor: R$ %,.2f%n",
                devedor.getSaldo());

        // Verifica se será necessária a venda forçada
        if (devedor.getSaldo() < valor) {

            System.out.println("Saldo insuficiente!");

            venderClubes(devedor, valor);
        }

        // Define quanto realmente poderá ser pago
        double valorPago = Math.min(
                devedor.getSaldo(), valor);

        devedor.pagar(valorPago);

        // Transfere o dinheiro ao credor
        if (credor != null && valorPago > 0) {

            if (taxaMando) {

                credor.receberTaxaMando(valorPago);

            } else {

                credor.receber(valorPago);
            }
        }

        System.out.printf(
                "Valor efetivamente pago: R$ %,.2f%n",
                valorPago);

        System.out.printf(
                "Saldo atualizado do devedor: R$ %,.2f%n",
                devedor.getSaldo());

        if (credor != null) {

            System.out.printf(
                    "Saldo atualizado do credor: R$ %,.2f%n",
                    credor.getSaldo());
        }

        // Verifica se a dívida foi totalmente quitada
        if (valorPago < valor) {

            double restante = arredondar(valor - valorPago);

            System.out.printf(
                    "Dívida não quitada: R$ %,.2f%n",
                    restante);

            eliminarJogador(devedor);

        } else {

            System.out.println(
                    "Pagamento realizado com sucesso!");
        }

        return valorPago;
    }

    // Venda forçada de clubes
    private void venderClubes(Jogador jogador,
                              double valorDivida) {

        System.out.println("\n===== VENDA FORÇADA =====");

        while (jogador.getSaldo() < valorDivida
                && !jogador.getClubes().isEmpty()) {

            // Localiza o clube de menor valor original
            Clube clube = buscarClubeMaisBarato(jogador);

            if (clube == null) {
                break;
            }

            // Venda por 50% do valor original
            double valorVenda = arredondar(
                    clube.getValorAquisicao() * 0.50);

            System.out.println("Clube vendido: "
                    + clube.getNome());

            System.out.printf(
                    "Valor original: R$ %,.2f%n",
                    clube.getValorAquisicao());

            System.out.printf(
                    "Valor da venda: R$ %,.2f%n",
                    valorVenda);

            // Remove o clube e devolve ao banco
            jogador.removerClube(clube);

            // Adiciona o dinheiro da venda ao saldo
            jogador.receber(valorVenda);

            System.out.println(
                    "Clube devolvido ao banco.");

            System.out.println(
                    "Multiplicador restaurado para 1.0.");

            System.out.printf(
                    "Saldo após a venda: R$ %,.2f%n",
                    jogador.getSaldo());
        }
    }

    // Busca manualmente o clube de menor valor
    private Clube buscarClubeMaisBarato(Jogador jogador) {

        Clube maisBarato = null;

        for (Clube clube : jogador.getClubes()) {

            if (maisBarato == null
                    || clube.getValorAquisicao()
                    < maisBarato.getValorAquisicao()) {

                maisBarato = clube;
            }
        }

        return maisBarato;
    }

    // Elimina o jogador por falência
    private void eliminarJogador(Jogador jogador) {

        if (jogador.estaEliminado()) {
            return;
        }

        System.out.println("\n===== FALÊNCIA =====");

        // Garante que nenhum clube permaneça com o jogador
        for (Clube clube : jogador.getClubes()) {

            jogador.removerClube(clube);

            System.out.println(clube.getNome()
                    + " devolvido ao banco.");
        }

        jogador.pagar(jogador.getSaldo());

        jogador.setStatus(StatusJogador.ELIMINADO);

        totalEliminados++;

        jogador.setOrdemEliminacao(totalEliminados);

        jogador.zerarTentativasSerieB();

        System.out.println("Jogador eliminado: "
                + jogador.getNome());

        System.out.println("Ordem de eliminação: "
                + jogador.getOrdemEliminacao());

        System.out.printf(
                "Saldo final: R$ %,.2f%n",
                jogador.getSaldo());

        System.out.printf(
                "Patrimônio final: R$ %,.2f%n",
                jogador.getPatrimonio());
    }
}

