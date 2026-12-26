package ui;

import game.Game;
import model.Card;
import model.Player;

public interface GameView {

    void exibirTitulo();

    void exibirMensagem(String mensagem);

    void exibirRegraAtivada(String nomeRegra);

    void exibirTrocaSwap(Card cartaJogador1, Card cartaJogador2);

    void exibirJogada(Player jogador, Card carta, board.Position posicao);

    void exibirCartaCapturada(
            Player capturador,
            Card carta,
            Player donoAnterior
    );

    void exibirTabuleiro(board.Board tabuleiro);

    void exibirPontuacao(Player jogador1, Player jogador2);

    void exibirResultado(
            Player jogador1,
            Player jogador2,
            board.Board tabuleiro
    );

    void exibirInicioNovaRodada(
            int rodada,
            Player jogadorInicial,
            String nomeRegra
    );

    void atualizarEstado(Game game, Player jogadorAtual);
}
