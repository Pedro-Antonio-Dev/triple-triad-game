package game;

import model.Card;
import model.CardType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CardCatalog {

    private static final Map<String, CardDefinition> CARTAS;

    static {
        Map<String, CardDefinition> cartas = new LinkedHashMap<>();
        adicionar(cartas, "032", "Tonberry", 3, 4, 4, 6, CardType.NEUTRAL);
        adicionar(cartas, "033", "Abyss Worm", 7, 5, 3, 2, CardType.EARTH);
        adicionar(cartas, "034", "Turtapod", 2, 7, 6, 3, CardType.NEUTRAL);
        adicionar(cartas, "035", "Vysage", 6, 5, 4, 5, CardType.NEUTRAL);
        adicionar(cartas, "036", "T-Rexaur", 4, 7, 2, 6, CardType.NEUTRAL);
        adicionar(cartas, "037", "Bomb", 2, 3, 6, 7, CardType.FIRE);
        adicionar(cartas, "038", "Blitz", 1, 7, 4, 6, CardType.THUNDER);
        adicionar(cartas, "039", "Wendigo", 7, 6, 1, 3, CardType.NEUTRAL);
        adicionar(cartas, "040", "Torama", 7, 4, 4, 4, CardType.NEUTRAL);
        adicionar(cartas, "041", "Imp", 3, 6, 3, 7, CardType.NEUTRAL);
        adicionar(cartas, "042", "Blue Dragon", 6, 3, 7, 2, CardType.POISON);
        adicionar(cartas, "043", "Adamantoise", 4, 6, 5, 5, CardType.EARTH);
        adicionar(cartas, "095", "Alexander", 9, 2, 4, 10, CardType.HOLY);
        adicionar(cartas, "096", "Phoenix", 7, 10, 7, 2, CardType.FIRE);
        adicionar(cartas, "097", "Bahamut", 10, 6, 2, 8, CardType.NEUTRAL);
        adicionar(cartas, "098", "Doomtrain", 3, 10, 10, 1, CardType.POISON);
        adicionar(cartas, "099", "Eden", 4, 10, 9, 4, CardType.NEUTRAL);
        adicionar(cartas, "100", "Ward", 10, 8, 2, 7, CardType.NEUTRAL);
        adicionar(cartas, "101", "Kiros", 6, 10, 6, 7, CardType.NEUTRAL);
        adicionar(cartas, "102", "Laguna", 5, 9, 3, 10, CardType.NEUTRAL);
        adicionar(cartas, "103", "Selphie", 10, 4, 6, 8, CardType.NEUTRAL);
        adicionar(cartas, "104", "Quistis", 9, 2, 10, 6, CardType.NEUTRAL);
        CARTAS = Collections.unmodifiableMap(cartas);
    }

    private CardCatalog() {
    }

    public static List<String> getIdsDisponiveis() {
        return new ArrayList<>(CARTAS.keySet());
    }

    public static Card criarCarta(String id) {
        CardDefinition definicao = CARTAS.get(id);
        if (definicao == null) {
            throw new IllegalArgumentException(
                    "Carta desconhecida: " + id
            );
        }
        return new Card(
                definicao.tipo,
                null,
                definicao.direita,
                definicao.esquerda,
                definicao.baixo,
                definicao.topo,
                definicao.nome,
                id
        );
    }

    private static void adicionar(
            Map<String, CardDefinition> cartas,
            String id,
            String nome,
            int topo,
            int esquerda,
            int baixo,
            int direita,
            CardType tipo
    ) {
        cartas.put(
                id,
                new CardDefinition(
                        nome,
                        topo,
                        esquerda,
                        baixo,
                        direita,
                        tipo
                )
        );
    }

    private record CardDefinition(
            String nome,
            int topo,
            int esquerda,
            int baixo,
            int direita,
            CardType tipo
    ) {
    }
}
