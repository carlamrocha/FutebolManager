
package service;

import model.Jogador;

import java.util.ArrayList;

public class Ranking {

    // Ordena os jogadores utilizando Selection Sort
    public ArrayList<Jogador> classificar(
            ArrayList<Jogador> jogadores) {

        // Cria uma cópia para preservar a ordem dos turnos
        ArrayList<Jogador> ranking =
                new ArrayList<>(jogadores);

        for (int i = 0; i < ranking.size() - 1; i++) {

            int melhor = i;

            for (int j = i + 1; j < ranking.size(); j++) {

                if (melhorClassificado(
                        ranking.get(j),
                        ranking.get(melhor))) {

                    melhor = j;
                }
            }

            // Realiza a troca de posições
            if (melhor != i) {

                Jogador auxiliar = ranking.get(i);

                ranking.set(i, ranking.get(melhor));

                ranking.set(melhor, auxiliar);
            }
        }

        return ranking;
    }

    // Compara dois jogadores
    private boolean melhorClassificado(
            Jogador a, Jogador b) {

        // Jogadores não eliminados ficam acima dos eliminados
        if (!a.estaEliminado() && b.estaEliminado()) {

            return true;
        }

        if (a.estaEliminado() && !b.estaEliminado()) {

            return false;
        }

        // Eliminados: ordem inversa de eliminação
        if (a.estaEliminado() && b.estaEliminado()) {

            return a.getOrdemEliminacao()
                    > b.getOrdemEliminacao();
        }

        // Primeiro critério: maior patrimônio
        if (a.getPatrimonio() != b.getPatrimonio()) {

            return a.getPatrimonio()
                    > b.getPatrimonio();
        }

        // Segundo critério: maior saldo
        return a.getSaldo() > b.getSaldo();
    }

    // Identifica o campeão
    public Jogador identificarCampeao(
            ArrayList<Jogador> jogadores) {

        ArrayList<Jogador> ranking =
                classificar(jogadores);

        if (ranking.isEmpty()
                || ranking.get(0).estaEliminado()) {

            return null;
        }

        return ranking.get(0);
    }
}

