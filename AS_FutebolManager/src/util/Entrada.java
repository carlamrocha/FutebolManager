
package util;

import java.util.Scanner;

public class Entrada {

    // Scanner utilizado para leitura dos dados
    private final Scanner scanner;

    // Construtor
    public Entrada() {
        this.scanner = new Scanner(System.in);
    }

    // Lê um texto não vazio
    public String lerTexto(String mensagem) {

        while (true) {

            System.out.print(mensagem);

            String texto = scanner.nextLine().trim();

            if (!texto.isEmpty()) {
                return texto;
            }

            System.out.println(
                    "Entrada inválida. Digite um texto.");
        }
    }

    // Lê um número inteiro
    public int lerInteiro(String mensagem) {

        while (true) {

            System.out.print(mensagem);

            String entrada = scanner.nextLine().trim();

            try {

                return Integer.parseInt(entrada);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Entrada inválida. Digite um número inteiro.");
            }
        }
    }

    // Lê um número inteiro dentro de um intervalo
    public int lerInteiro(String mensagem, int minimo, int maximo) {

        while (true) {

            int valor = lerInteiro(mensagem);

            if (valor >= minimo && valor <= maximo) {
                return valor;
            }

            System.out.println(
                    "Digite um valor entre "
                            + minimo + " e " + maximo + ".");
        }
    }

    // Lê um número inteiro positivo
    public int lerInteiroPositivo(String mensagem) {

        while (true) {

            int valor = lerInteiro(mensagem);

            if (valor > 0) {
                return valor;
            }

            System.out.println(
                    "O valor deve ser maior que zero.");
        }
    }

    // Lê um número decimal
    public double lerDouble(String mensagem) {

        while (true) {

            System.out.print(mensagem);

            String entrada = scanner.nextLine().trim();

            // Aceita vírgula ou ponto como separador decimal
            entrada = entrada.replace(",", ".");

            try {

                double valor = Double.parseDouble(entrada);

                if (Double.isFinite(valor)) {
                    return valor;
                }

                System.out.println("Digite um valor válido.");

            } catch (NumberFormatException e) {

                System.out.println(
                        "Entrada inválida. Digite um número.");
            }
        }
    }

    // Lê um número decimal positivo
    public double lerDoublePositivo(String mensagem) {

        while (true) {

            double valor = lerDouble(mensagem);

            if (valor > 0) {
                return valor;
            }

            System.out.println(
                    "O valor deve ser maior que zero.");
        }
    }

    // Lê uma resposta de confirmação
    public boolean confirmar(String mensagem) {

        while (true) {

            System.out.print(mensagem + " (S/N): ");

            String resposta = scanner.nextLine().trim();

            if (resposta.equalsIgnoreCase("S")) {
                return true;
            }

            if (resposta.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println(
                    "Resposta inválida. Digite S ou N.");
        }
    }

    // Aguarda o usuário pressionar Enter
    public void pausar() {

        System.out.println(
                "\nPressione ENTER para continuar...");

        scanner.nextLine();
    }

    // Encerra o Scanner
    public void fechar() {
        scanner.close();
    }
}

