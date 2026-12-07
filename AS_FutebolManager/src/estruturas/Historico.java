
package estruturas;

import java.util.ArrayList;

public class Historico {

    // Fila que armazena os registros das jogadas
    private final Fila<String> registros;

    // Quantidade máxima de registros
    private int limite;

    // Construtor com limite padrão
    public Historico() {
        this(10);
    }

    // Construtor com limite personalizado
    public Historico(int limite) {

        this.registros = new Fila<>();

        if (limite > 0) {
            this.limite = limite;
        } else {
            this.limite = 10;
        }
    }

    // Retorna o limite do histórico
    public int getLimite() {
        return limite;
    }

    // Altera o limite do histórico
    public void setLimite(int limite) {

        if (limite > 0) {

            this.limite = limite;

            // Remove os registros mais antigos
            while (registros.getTamanho() > limite) {
                registros.desenfileirar();
            }
        }
    }

    // Retorna a quantidade de registros
    public int getQuantidadeRegistros() {
        return registros.getTamanho();
    }

    // Registra uma jogada
    public void registrarJogada(int rodada,
                                String jogador,
                                int dado1,
                                int dado2,
                                String destino,
                                String efeito) {

        String registro =
                "Rodada: " + rodada
                        + " | Jogador: " + jogador
                        + " | Dados: " + dado1 + " + " + dado2
                        + " = " + (dado1 + dado2)
                        + " | Destino: " + destino
                        + " | Efeito: " + efeito;

        adicionarRegistro(registro);
    }

    // Adiciona um registro respeitando o limite
    public void adicionarRegistro(String registro) {

        if (registro == null || registro.isBlank()) {
            return;
        }

        // Remove o registro mais antigo se a fila estiver cheia
        while (registros.getTamanho() >= limite) {
            registros.desenfileirar();
        }

        // Insere o novo registro no final
        registros.enfileirar(registro);
    }

    // Retorna os registros para consulta e relatório
    public ArrayList<String> getRegistros() {
        return registros.listarElementos();
    }

    // Exibe o histórico sem remover os registros
    public void exibirHistorico() {

        System.out.println("\n========== HISTÓRICO ==========");

        if (registros.estaVazia()) {

            System.out.println("Nenhuma jogada registrada.");

        } else {

            System.out.println("Registros armazenados: "
                    + registros.getTamanho()
                    + "/" + limite);

            System.out.println();

            registros.exibirFila();
        }

        System.out.println("===============================");
    }

    // Limpa o histórico
    public void limpar() {
        registros.limpar();
    }
}

