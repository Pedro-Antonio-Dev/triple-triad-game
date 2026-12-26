package game;

import board.Board;
import board.Position;
import model.Card;
import model.Direction;
import model.Player;
import rules.GameRule;
import ui.GameView;

import java.util.List;

public class GameController {

    private final Game game;
    private final GameView ui;

    private Player jogadorAtual;
    private boolean partidaEncerrada;
    private String regraDaNovaRodada;
    private int rodada;

    public GameController(Game game, GameView ui) {
        if (game == null) {
            throw new IllegalArgumentException("O jogo não pode ser nulo.");
        }
        if (ui == null) {
            throw new IllegalArgumentException("A interface não pode ser nula.");
        }

        this.game = game;
        this.ui = ui;
        this.partidaEncerrada = false;
        this.rodada = 1;
    }

    public void iniciarPartida() {
        game.distribuirCartas();
        jogadorAtual = game.getJogador1();
        game.setEstado(GameState.EM_ANDAMENTO);
        ui.exibirTitulo();

        for (GameRule regra : game.getRegrasAtivas()) {
            regra.aoIniciarPartida(game).forEach(ui::exibirMensagem);
            if (regra.getNome().equals("All Open")
                    || regra.getNome().equals("Swap")) {
                ui.exibirRegraAtivada(regra.getNome());
            }
            if (regra.getNome().equals("Swap")) {
                List<Card> cartasTrocadas = regra.getCartasTrocadas();
                if (cartasTrocadas.size() == 2) {
                    ui.exibirTrocaSwap(
                            cartasTrocadas.get(0),
                            cartasTrocadas.get(1)
                    );
                }
            }
        }
        ui.exibirPontuacao(game.getJogador1(), game.getJogador2());
        ui.atualizarEstado(game, jogadorAtual);
    }

    public boolean validarJogada(Card carta, int linha, int coluna) {
        return carta != null
                && jogadorAtual != null
                && jogadorAtual.possuiCarta(carta)
                && game.getTabuleiro().isPosicaoVazia(linha, coluna);
    }

    public boolean jogarCarta(Card carta, Position posicao) {
        if (posicao == null
                || !validarJogada(
                        carta, posicao.getLinha(), posicao.getColuna()
                )) {
            return false;
        }

        Board tabuleiro = game.getTabuleiro();
        carta.setDono(jogadorAtual);
        tabuleiro.colocarCarta(posicao.getLinha(), posicao.getColuna(), carta);
        jogadorAtual.removerCarta(carta);
        ui.exibirJogada(jogadorAtual, carta, posicao);

        aplicarCapturas(carta, posicao);
        ui.exibirTabuleiro(tabuleiro);
        ui.exibirPontuacao(game.getJogador1(), game.getJogador2());

        if (verificarFimDePartida()) {
            if (!iniciarNovaRodadaSeNecessario()) {
                finalizarPartida();
                return true;
            } else {
                jogadorAtual = obterOponente(jogadorAtual);
                rodada++;
                ui.exibirRegraAtivada(regraDaNovaRodada);
                ui.exibirInicioNovaRodada(
                        rodada,
                        jogadorAtual,
                        regraDaNovaRodada
                );
            }
        } else {
            jogadorAtual = obterOponente(jogadorAtual);
        }

        ui.atualizarEstado(game, jogadorAtual);
        return true;
    }

    private void aplicarCapturas(Card carta, Position posicao) {
        for (GameRule regra : game.getRegrasAtivas()) {
            List<Position> capturasEspeciais =
                    regra.aplicarCapturasEspeciais(game, posicao, carta)
                            .stream()
                            .distinct()
                            .toList();
            if (!capturasEspeciais.isEmpty()) {
                ui.exibirRegraAtivada(regra.getNome());
                ui.exibirMensagem(
                        "Regra " + regra.getNome()
                                + " ativada: vizinhos com somas iguais foram capturados."
                );
                for (Position posicaoCapturada : capturasEspeciais) {
                    if (capturarCarta(posicaoCapturada)) {
                        aplicarCapturasEmCadeia(
                                game.getTabuleiro()
                                        .getCell(
                                                posicaoCapturada.getLinha(),
                                                posicaoCapturada.getColuna()
                                        )
                                        .getCarta(),
                                posicaoCapturada
                        );
                    }
                }
            }
        }

        compararVizinho(carta, posicao, -1, 0,
                Direction.TOP, Direction.BOTTOM);
        compararVizinho(carta, posicao, 1, 0,
                Direction.BOTTOM, Direction.TOP);
        compararVizinho(carta, posicao, 0, -1,
                Direction.LEFT, Direction.RIGHT);
        compararVizinho(carta, posicao, 0, 1,
                Direction.RIGHT, Direction.LEFT);
    }

    private void compararVizinho(
            Card cartaJogada,
            Position posicao,
            int deslocamentoLinha,
            int deslocamentoColuna,
            Direction direcaoJogada,
            Direction direcaoVizinho
    ) {
        int linha = posicao.getLinha() + deslocamentoLinha;
        int coluna = posicao.getColuna() + deslocamentoColuna;
        Board tabuleiro = game.getTabuleiro();
        if (!tabuleiro.isPosicaoValida(linha, coluna)) {
            return;
        }

        Card cartaVizinha = tabuleiro.getCell(linha, coluna).getCarta();
        if (cartaVizinha == null
                || cartaVizinha.getDono() == null
                || cartaVizinha.getDono() == jogadorAtual) {
            return;
        }

        if (cartaJogada.getValor(direcaoJogada)
                > cartaVizinha.getValor(direcaoVizinho)) {
            capturarCarta(new Position(linha, coluna));
        }
    }

    private void aplicarCapturasEmCadeia(
            Card cartaCapturada,
            Position posicao
    ) {
        compararVizinho(cartaCapturada, posicao, -1, 0,
                Direction.TOP, Direction.BOTTOM);
        compararVizinho(cartaCapturada, posicao, 1, 0,
                Direction.BOTTOM, Direction.TOP);
        compararVizinho(cartaCapturada, posicao, 0, -1,
                Direction.LEFT, Direction.RIGHT);
        compararVizinho(cartaCapturada, posicao, 0, 1,
                Direction.RIGHT, Direction.LEFT);
    }

    private boolean capturarCarta(Position posicao) {
        Card carta = game.getTabuleiro()
                .getCell(posicao.getLinha(), posicao.getColuna())
                .getCarta();
        if (carta == null || carta.getDono() == null
                || carta.getDono() == jogadorAtual) {
            return false;
        }

        Player donoAnterior = carta.getDono();
        carta.setDono(jogadorAtual);
        jogadorAtual.ganharPonto();
        donoAnterior.perderPonto();
        verificarConservacaoDaPontuacao();
        ui.exibirCartaCapturada(jogadorAtual, carta, donoAnterior);
        return true;
    }

    private void verificarConservacaoDaPontuacao() {
        if (game.getJogador1().getPontos()
                + game.getJogador2().getPontos() != 10) {
            throw new IllegalStateException(
                    "A soma dos pontos dos jogadores deve permanecer 10."
            );
        }
    }

    private Player obterOponente(Player jogador) {
        return jogador == game.getJogador1()
                ? game.getJogador2()
                : game.getJogador1();
    }

    private boolean iniciarNovaRodadaSeNecessario() {
        for (GameRule regra : game.getRegrasAtivas()) {
            if (regra.aoFinalizarPartida(game)) {
                regraDaNovaRodada = regra.getNome();
                return true;
            }
        }
        return false;
    }

    public boolean verificarFimDePartida() {
        return game.getTabuleiro().todasAsCelulasPreenchidas();
    }

    public void finalizarPartida() {
        partidaEncerrada = true;
        game.setEstado(GameState.FINALIZADO);
        ui.exibirResultado(
                game.getJogador1(),
                game.getJogador2(),
                game.getTabuleiro()
        );
    }

    public Player getJogadorAtual() {
        return jogadorAtual;
    }

    public boolean isPartidaEncerrada() {
        return partidaEncerrada;
    }

    public Game getGame() {
        return game;
    }
}
