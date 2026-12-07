
package service;

import estruturas.Baralho;
import model.Carta;
import model.Jogador;
import model.TipoCarta;

import java.util.ArrayList;

public class EfeitosCartas {

    private final Baralho baralho;
    private final Financeiro financeiro;
    private final Movimentacao movimentacao;
    private final SerieB serieB;

    // Construtor
    public EfeitosCartas(
            Baralho baralho,
            Financeiro financeiro,
            Movimentacao movimentacao,
            SerieB serieB) {

        this.baralho = baralho;
        this.financeiro = financeiro;
        this.movimentacao = movimentacao;
        this.serieB = serieB;
    }

    // Retira uma carta do topo e aplica seu efeito
    // Retorna true quando a carta provoca movimentação
    public boolean sortearCarta(
            Jogador jogador,
            ArrayList<Jogador> jogadores) {

        if (jogador.estaEliminado()) {
            return false;
        }

        System.out.println("\n===== SORTE / REVÉS =====");

        System.out.println("Jogador: " + jogador.getNome());

        Carta carta = baralho.comprarCarta();

        if (carta == null) {

            System.out.println(
                    "Nenhuma carta disponível.");

            return false;
        }

        System.out.println("Carta número: " + carta.getId());

        System.out.println("Descrição: "
                + carta.getDescricao());

        System.out.printf(
                "Saldo anterior: R$ %,.2f%n",
                jogador.getSaldo());

        // Aplica o efeito da carta
        boolean houveMovimentacao =
                aplicarEfeito(jogador, carta, jogadores);

        // Envia a carta utilizada para a pilha de descarte
        baralho.descartarCarta(carta);

        System.out.println(
                "\nCarta enviada para a pilha de descarte.");

        System.out.println("Cartas disponíveis: "
                + baralho.getQuantidadeDisponiveis());

        System.out.println("Cartas descartadas: "
                + baralho.getQuantidadeDescartadas());

        System.out.printf(
                "Saldo atualizado: R$ %,.2f%n",
                jogador.getSaldo());

        return houveMovimentacao;
    }

    // Identifica e executa o efeito da carta
    private boolean aplicarEfeito(
            Jogador jogador,
            Carta carta,
            ArrayList<Jogador> jogadores) {

        switch (carta.getTipo()) {

            // Cartas 1, 5 e 6
            case TipoCarta.RECEBER:

                financeiro.receberDoBanco(
                        jogador,
                        carta.getValor(),
                        carta.getDescricao());

                break;

            // Cartas 7 e 11
            case TipoCarta.PAGAR:

                financeiro.pagarAoBanco(
                        jogador,
                        carta.getValor(),
                        carta.getDescricao());

                break;

            // Carta 2
            case TipoCarta.AVANCAR:

                movimentacao.avancar(
                        jogador,
                        carta.getQuantidadeCasas());

                return true;

            // Carta 10
            case TipoCarta.RETROCEDER:

                movimentacao.retroceder(
                        jogador,
                        carta.getQuantidadeCasas());

                return true;

            // Carta 3
            case TipoCarta.IR_INICIO:

                movimentacao.avancarAteInicio(jogador);

                return true;

            // Carta 9
            case TipoCarta.IR_SERIE_B:

                serieB.rebaixar(jogador);

                // O rebaixamento já foi processado.
                // Não é necessário aplicar outro efeito.
                return false;

            // Carta 4
            case TipoCarta.RECEBER_DE_TODOS:

                receberDeTodos(
                        jogador,
                        jogadores,
                        carta.getValor());

                break;

            // Carta 8
            case TipoCarta.PAGAR_A_TODOS:

                pagarATodos(
                        jogador,
                        jogadores,
                        carta.getValor());

                break;

            // Carta 12
            case TipoCarta.PERDER_PERCENTUAL:

                perderPercentual(
                        jogador,
                        carta.getValor());

                break;

            default:

                System.out.println(
                        "Tipo de carta não reconhecido.");

                break;
        }

        return false;
    }

    // Recebe dinheiro dos demais jogadores
    private void receberDeTodos(
            Jogador beneficiado,
            ArrayList<Jogador> jogadores,
            double valor) {

        System.out.println(
                "\n===== RECEBIMENTO DOS ADVERSÁRIOS =====");

        double totalRecebido = 0;

        for (Jogador adversario : jogadores) {

            if (adversario != beneficiado
                    && !adversario.estaEliminado()) {

                double valorPago =
                        financeiro.pagarAoJogador(
                                adversario,
                                beneficiado,
                                valor,
                                "Carta de Sorte/Revés");

                totalRecebido += valorPago;
            }
        }

        System.out.printf(
                "Total recebido: R$ %,.2f%n",
                totalRecebido);
    }

    // Paga dinheiro aos demais jogadores
    private void pagarATodos(
            Jogador pagador,
            ArrayList<Jogador> jogadores,
            double valor) {

        System.out.println(
                "\n===== PAGAMENTO AOS ADVERSÁRIOS =====");

        double totalPago = 0;

        for (Jogador adversario : jogadores) {

            // Interrompe os pagamentos em caso de falência
            if (pagador.estaEliminado()) {

                System.out.println(
                        "Pagamentos interrompidos por falência.");

                break;
            }

            if (adversario != pagador
                    && !adversario.estaEliminado()) {

                double valorPago =
                        financeiro.pagarAoJogador(
                                pagador,
                                adversario,
                                valor,
                                "Carta de Sorte/Revés");

                totalPago += valorPago;
            }
        }

        System.out.printf(
                "Total pago: R$ %,.2f%n",
                totalPago);
    }

    // Calcula a perda percentual do patrimônio
    private void perderPercentual(
            Jogador jogador,
            double percentual) {

        double patrimonio = jogador.getPatrimonio();

        double valorPerda = Math.round(
                patrimonio * percentual * 100.0)
                / 100.0;

        System.out.println(
                "\n===== PERDA PATRIMONIAL =====");

        System.out.printf(
                "Patrimônio atual: R$ %,.2f%n",
                patrimonio);

        System.out.printf(
                "Percentual de perda: %.0f%%%n",
                percentual * 100);

        System.out.printf(
                "Valor a pagar: R$ %,.2f%n",
                valorPerda);

        financeiro.pagarAoBanco(
                jogador,
                valorPerda,
                "Problemas financeiros");
    }
}

