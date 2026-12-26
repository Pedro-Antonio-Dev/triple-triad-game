package game;

import board.Board;
import model.Card;
import model.Player;
import rules.GameRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GameFactory {

    private GameFactory() {
    }

    public static Game criarJogo(List<GameRule> regrasAtivas) {
        List<Card> maoJogador1 = new ArrayList<>();
        List<Card> maoJogador2 = new ArrayList<>();
        Player jogador1 = new Player(
                1, maoJogador1, 5, "Jogador 1"
        );
        Player jogador2 = new Player(
                2, maoJogador2, 5, "Jogador 2"
        );

        List<Card> baralho = criarBaralho();
        return new Game(
                GameState.AGUARDANDO,
                regrasAtivas,
                baralho,
                new Board(),
                jogador2,
                jogador1
        );
    }

    private static List<Card> criarBaralho() {
        List<String> imagensDisponiveis =
                CardCatalog.getIdsDisponiveis();
        Collections.shuffle(imagensDisponiveis);

        List<Card> baralho = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            baralho.add(CardCatalog.criarCarta(
                    imagensDisponiveis.get(i)
            ));
        }
        return baralho;
    }
}
