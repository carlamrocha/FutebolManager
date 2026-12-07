
package service;

public class DadosTeste {

    // Carrega os dados para uma partida de teste
    public static void carregar(
            CadastroJogadores cadastroJogadores,
            CadastroClubes cadastroClubes) {

        // Limpa os cadastros anteriores
        cadastroJogadores.limpar();
        cadastroClubes.limpar();

        // Cadastro automático dos jogadores
        cadastroJogadores.cadastrar("Jogador 1");
        cadastroJogadores.cadastrar("Jogador 2");
        cadastroJogadores.cadastrar("Jogador 3");
        cadastroJogadores.cadastrar("Jogador 4");

        // Cadastro automático dos clubes
        // Nome, valor de aquisição e taxa de mando

        cadastroClubes.cadastrar(
                "Grêmio", 250000, 25000);

        cadastroClubes.cadastrar(
                "Internacional", 240000, 24000);

        cadastroClubes.cadastrar(
                "Flamengo", 350000, 35000);

        cadastroClubes.cadastrar(
                "Palmeiras", 330000, 33000);

        cadastroClubes.cadastrar(
                "Corinthians", 300000, 30000);

        cadastroClubes.cadastrar(
                "São Paulo", 280000, 28000);

        cadastroClubes.cadastrar(
                "Santos", 200000, 20000);

        cadastroClubes.cadastrar(
                "Vasco", 180000, 18000);

        cadastroClubes.cadastrar(
                "Botafogo", 220000, 22000);

        cadastroClubes.cadastrar(
                "Fluminense", 210000, 21000);

        cadastroClubes.cadastrar(
                "Cruzeiro", 230000, 23000);

        cadastroClubes.cadastrar(
                "Atlético Mineiro", 260000, 26000);

        // Confirmação do carregamento
        System.out.println(
                "\n===== DADOS DE TESTE CARREGADOS =====");

        System.out.println("Jogadores cadastrados: "
                + cadastroJogadores.getQuantidade());

        System.out.println("Clubes cadastrados: "
                + cadastroClubes.getQuantidade());

        System.out.println(
                "Dados carregados com sucesso!");

        System.out.println(
                "====================================");
    }
}

