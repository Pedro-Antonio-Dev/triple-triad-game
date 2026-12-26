import board.Position;
import game.Game;
import game.GameController;
import game.GameFactory;
import model.Card;
import model.Player;
import rules.AllOpenRule;
import rules.GameRule;
import rules.PlusRule;
import rules.SuddenDeathRule;
import rules.SwapRule;
import ui.TerminalUI;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TerminalMain {

    public static void main(String[] args) {
        TerminalUI ui = new TerminalUI();
        List<GameRule> regrasAtivas = new ArrayList<>();

        if (!selecionarRegras(ui, regrasAtivas)) {
            return;
        }

        Game game = GameFactory.criarJogo(regrasAtivas);
        GameController controller = new GameController(game, ui);
        controller.iniciarPartida();

        while (!controller.isPartidaEncerrada()) {
            Player jogadorAtual = controller.getJogadorAtual();
            Player oponente = jogadorAtual == game.getJogador1()
                    ? game.getJogador2()
                    : game.getJogador1();
            boolean mostrarMaos = game.getRegrasAtivas().stream()
                    .anyMatch(regra ->
                            regra.podeExibirMaoDoOponente(
                                    game, jogadorAtual
                            ));

            if (!mostrarMaos
                    && !ui.aguardarConfirmacaoDeTurno(jogadorAtual)) {
                return;
            }

            ui.exibirEstadoJogo(
                    jogadorAtual,
                    oponente,
                    game.getTabuleiro(),
                    mostrarMaos
            );

            Card carta = ui.solicitarCarta(jogadorAtual).orElse(null);
            if (carta == null) {
                return;
            }
            Position posicao = ui.solicitarPosicao(
                    game.getTabuleiro()
            ).orElse(null);
            if (posicao == null) {
                return;
            }

            if (!controller.jogarCarta(carta, posicao)) {
                ui.exibirMensagem("Jogada inválida.");
            }
        }
    }

    private static boolean selecionarRegras(
            TerminalUI ui,
            List<GameRule> regrasAtivas
    ) {
        Optional<Boolean> allOpen =
                ui.solicitarAtivacaoRegra("All Open");
        if (allOpen.isEmpty()) {
            return false;
        }
        if (allOpen.get()) {
            regrasAtivas.add(new AllOpenRule());
        }
        Optional<Boolean> swap = ui.solicitarAtivacaoRegra("Swap");
        if (swap.isEmpty()) {
            return false;
        }
        if (swap.get()) {
            regrasAtivas.add(new SwapRule());
        }
        Optional<Boolean> plus = ui.solicitarAtivacaoRegra("Plus");
        if (plus.isEmpty()) {
            return false;
        }
        if (plus.get()) {
            regrasAtivas.add(new PlusRule());
        }
        Optional<Boolean> suddenDeath =
                ui.solicitarAtivacaoRegra("Sudden Death");
        if (suddenDeath.isEmpty()) {
            return false;
        }
        if (suddenDeath.get()) {
            regrasAtivas.add(new SuddenDeathRule());
        }
        return true;
    }
}
