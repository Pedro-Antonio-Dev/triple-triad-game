package ui;

import board.Board;
import board.Position;
import game.Game;
import game.GameController;
import game.GameFactory;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import model.Card;
import model.Direction;
import model.Player;
import rules.AllOpenRule;
import rules.GameRule;
import rules.PlusRule;
import rules.SuddenDeathRule;
import rules.SwapRule;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JavaFXUI extends Application implements GameView {

    private Stage stage;
    private GameController controller;
    private Card cartaSelecionada;
    private Label turnoLabel;
    private Label statusLabel;
    private String turnoAtual = "";
    private String statusAtual = "Selecione uma carta e uma célula.";
    private boolean allOpenAtiva;
    private boolean swapAtivo;
    private boolean plusAtivo;
    private boolean suddenDeathAtivo;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("Triple Triad");
        stage.setMinWidth(1200);
        stage.setMinHeight(900);
        stage.setScene(criarCenaConfiguracao());
        stage.show();
    }

    private Scene criarCenaConfiguracao() {
        Label titulo = new Label("TRIPLE TRIAD");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 46));
        titulo.setTextFill(Color.web("#f2c94c"));

        Label instrucoes = new Label(
                "Ative as regras desejadas e comece a partida."
        );
        instrucoes.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        instrucoes.setTextFill(Color.WHITE);
        CheckBox allOpen = new CheckBox("All Open");
        CheckBox swap = new CheckBox("Swap");
        CheckBox plus = new CheckBox("Plus");
        CheckBox suddenDeath = new CheckBox("Sudden Death");
        for (CheckBox regra : List.of(
                allOpen, swap, plus, suddenDeath
        )) {
            regra.setTextFill(Color.WHITE);
            regra.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        }

        Button iniciar = new Button("Iniciar partida");
        iniciar.setPrefWidth(300);
        iniciar.setPrefHeight(52);
        iniciar.setStyle(
                "-fx-font-size: 19;"
                        + "-fx-font-weight: bold;"
        );
        iniciar.setOnAction(evento -> iniciarPartida(
                allOpen.isSelected(),
                swap.isSelected(),
                plus.isSelected(),
                suddenDeath.isSelected()
        ));

        Button trocarRegras = new Button("Trocar regras");
        trocarRegras.setPrefHeight(52);
        trocarRegras.setStyle(
                "-fx-font-size: 19;"
                        + "-fx-font-weight: bold;"
        );
        trocarRegras.setOnAction(evento -> {
            allOpen.setSelected(false);
            swap.setSelected(false);
            plus.setSelected(false);
            suddenDeath.setSelected(false);
            stage.setScene(criarCenaConfiguracao());
        });

        HBox botoes = new HBox(12, trocarRegras, iniciar);
        botoes.setAlignment(Pos.CENTER);

        VBox regras = new VBox(18, allOpen, swap, plus, suddenDeath);
        regras.setAlignment(Pos.CENTER_LEFT);

        VBox conteudo = new VBox(30, titulo, instrucoes, regras, botoes);
        conteudo.setAlignment(Pos.CENTER);
        conteudo.setPadding(new Insets(40));
        conteudo.setStyle(
                "-fx-background-color: #111827;"
                        + "-fx-text-fill: white;"
        );
        return new Scene(conteudo, 1200, 900);
    }

    private void iniciarPartida(
            boolean allOpen,
            boolean swap,
            boolean plus,
            boolean suddenDeath
    ) {
        allOpenAtiva = allOpen;
        swapAtivo = swap;
        plusAtivo = plus;
        suddenDeathAtivo = suddenDeath;
        cartaSelecionada = null;
        turnoAtual = "";
        statusAtual = "Selecione uma carta e uma célula.";

        List<GameRule> regrasAtivas = new ArrayList<>();
        if (allOpen) {
            regrasAtivas.add(new AllOpenRule());
        }
        if (swap) {
            regrasAtivas.add(new SwapRule());
        }
        if (plus) {
            regrasAtivas.add(new PlusRule());
        }
        if (suddenDeath) {
            regrasAtivas.add(new SuddenDeathRule());
        }

        Game game = GameFactory.criarJogo(regrasAtivas);
        controller = new GameController(game, this);
        controller.iniciarPartida();
    }

    @Override
    public void exibirTitulo() {
        statusAtual = "Partida iniciada.";
    }

    @Override
    public void exibirMensagem(String mensagem) {
        statusAtual = mensagem;
        if (statusLabel != null) {
            statusLabel.setText(mensagem);
            statusLabel.setTextFill(Color.WHITE);
        }
    }

    @Override
    public void exibirRegraAtivada(String nomeRegra) {
        String aviso = "Regra " + nomeRegra + " utilizada!";
        statusAtual = aviso;
        if (statusLabel != null) {
            statusLabel.setText(aviso);
            statusLabel.setTextFill(Color.web("#f2c94c"));
        }
    }

    @Override
    public void exibirTrocaSwap(Card cartaJogador1, Card cartaJogador2) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Regra Swap");
        alerta.setHeaderText(null);
        alerta.setGraphic(null);
        alerta.initOwner(stage);

        Label titulo = new Label("Swap");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titulo.setTextFill(Color.WHITE);

        VBox carta1 = criarCardSwap("1", cartaJogador1);
        VBox carta2 = criarCardSwap("2", cartaJogador2);

        Label seta = new Label("\u21c4");
        seta.setFont(Font.font("Arial", FontWeight.BOLD, 34));
        seta.setTextFill(Color.WHITE);

        HBox cartas = new HBox(20, carta1, seta, carta2);
        cartas.setAlignment(Pos.CENTER);

        Label texto = new Label(
                "Jogador 1 entregou " + cartaJogador1.getNome()
                        + " e recebeu " + cartaJogador2.getNome() + "."
        );
        texto.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        texto.setTextFill(Color.WHITE);
        texto.setWrapText(true);
        texto.setAlignment(Pos.CENTER);

        VBox conteudo = new VBox(18, titulo, cartas, texto);
        conteudo.setAlignment(Pos.CENTER);
        conteudo.setPadding(new Insets(20));
        conteudo.setStyle(
                "-fx-background-color: #17343b;"
                        + "-fx-border-color: #f2c94c;"
                        + "-fx-border-width: 2;"
                        + "-fx-border-radius: 12;"
                        + "-fx-background-radius: 12;"
        );

        alerta.getDialogPane().setContent(conteudo);
        alerta.getDialogPane().setStyle(
                "-fx-background-color: #17343b;"
                        + "-fx-border-color: #f2c94c;"
                        + "-fx-border-width: 2;"
                        + "-fx-border-radius: 12;"
                        + "-fx-background-radius: 12;"
        );
        alerta.getDialogPane().setPrefWidth(620);
        alerta.getDialogPane().setPrefHeight(430);

        ButtonType continuar = new ButtonType(
                "Continuar",
                ButtonBar.ButtonData.OK_DONE
        );
        alerta.getButtonTypes().setAll(continuar);
        estilizarBotaoDialogo(alerta, continuar, true);
        alerta.showAndWait();
    }

    private VBox criarCardSwap(String numero, Card carta) {
        Label indice = new Label(numero);
        indice.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        indice.setTextFill(Color.WHITE);

        VBox card = new VBox(
                6,
                indice,
                criarVisualCarta(carta, 145, 195)
        );
        card.setAlignment(Pos.CENTER);
        return card;
    }

    @Override
    public void exibirJogada(
            Player jogador,
            Card carta,
            Position posicao
    ) {
        exibirMensagem(
                jogador.getNome() + " colocou " + carta.getNome()
                        + " em (" + posicao.getLinha() + ", "
                        + posicao.getColuna() + ")."
        );
    }

    @Override
    public void exibirCartaCapturada(
            Player capturador,
            Card carta,
            Player donoAnterior
    ) {
        exibirMensagem(
                capturador.getNome() + " capturou " + carta.getNome()
                        + " de " + donoAnterior.getNome() + "."
        );
    }

    @Override
    public void exibirTabuleiro(Board tabuleiro) {
        // O tabuleiro é redesenhado por atualizarEstado.
    }

    @Override
    public void exibirPontuacao(Player jogador1, Player jogador2) {
        // Os pontos são exibidos nos painéis individuais das mãos.
    }

    @Override
    public void exibirResultado(
            Player jogador1,
            Player jogador2,
            Board tabuleiro
    ) {
        int cartasJogador1 = tabuleiro.contarCartasJogador(jogador1);
        int cartasJogador2 = tabuleiro.contarCartasJogador(jogador2);
        String vencedor;
        if (cartasJogador1 > cartasJogador2) {
            vencedor = jogador1.getNome();
        } else if (cartasJogador2 > cartasJogador1) {
            vencedor = jogador2.getNome();
        } else {
            vencedor = "Empate";
        }

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Fim de jogo");
        alerta.setHeaderText(null);
        alerta.setGraphic(null);
        alerta.initOwner(stage);

        Label titulo = criarLabelDialogo("Fim de jogo", 32);
        Label subtitulo = criarLabelDialogo("Resultado final", 20);
        subtitulo.setTextFill(Color.web("#f2c94c"));

        VBox placarJogador1 = criarCardPlacar(
                jogador1.getNome(), cartasJogador1
        );
        VBox placarJogador2 = criarCardPlacar(
                jogador2.getNome(), cartasJogador2
        );
        HBox placar = new HBox(24, placarJogador1, placarJogador2);
        placar.setAlignment(Pos.CENTER);

        Label vencedorLabel = criarLabelDialogo(
                vencedor.equals("Empate")
                        ? "Partida empatada"
                        : "Vencedor: " + vencedor,
                24
        );
        vencedorLabel.setTextFill(Color.web("#f2c94c"));

        VBox conteudo = new VBox(
                18, titulo, subtitulo, placar, vencedorLabel
        );
        conteudo.setAlignment(Pos.CENTER);
        conteudo.setPadding(new Insets(24));
        conteudo.setStyle(estiloPainelDialogo());

        alerta.getDialogPane().setContent(conteudo);
        configurarDialogo(alerta, 620, 470);
        ButtonType voltarInicio = new ButtonType("Voltar ao início");
        ButtonType reiniciar = new ButtonType("Reiniciar");
        ButtonType fechar = new ButtonType(
                "Fechar",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );
        alerta.getButtonTypes().setAll(voltarInicio, reiniciar, fechar);
        estilizarBotaoDialogo(alerta, voltarInicio, true);
        estilizarBotaoDialogo(alerta, reiniciar, false);
        estilizarBotaoDialogo(alerta, fechar, false);

        Optional<ButtonType> escolha = alerta.showAndWait();
        if (escolha.isPresent() && escolha.get() == voltarInicio) {
            stage.setScene(criarCenaConfiguracao());
        } else if (escolha.isPresent() && escolha.get() == reiniciar) {
            reiniciarPartida();
        }
    }

    private VBox criarCardPlacar(String nomeJogador, int pontos) {
        Label nome = criarLabelDialogo(nomeJogador, 18);
        Label pontuacao = criarLabelDialogo(String.valueOf(pontos), 42);
        pontuacao.setTextFill(Color.web("#f2c94c"));
        VBox card = new VBox(8, nome, pontuacao);
        card.setAlignment(Pos.CENTER);
        card.setMinSize(190, 130);
        card.setStyle(
                "-fx-background-color: #1f2937;"
                        + "-fx-border-color: #4b5563;"
                        + "-fx-border-width: 2;"
                        + "-fx-border-radius: 10;"
                        + "-fx-background-radius: 10;"
        );
        return card;
    }

    private Label criarLabelDialogo(String texto, double tamanho) {
        Label label = new Label(texto);
        label.setFont(Font.font("Arial", FontWeight.BOLD, tamanho));
        label.setTextFill(Color.WHITE);
        label.setAlignment(Pos.CENTER);
        return label;
    }

    private void configurarDialogo(
            Alert alerta,
            double largura,
            double altura
    ) {
        alerta.getDialogPane().setStyle(estiloPainelDialogo());
        alerta.getDialogPane().setPrefWidth(largura);
        alerta.getDialogPane().setPrefHeight(altura);
    }

    private String estiloPainelDialogo() {
        return "-fx-background-color: #17343b;"
                + "-fx-border-color: #f2c94c;"
                + "-fx-border-width: 2;"
                + "-fx-border-radius: 12;"
                + "-fx-background-radius: 12;";
    }

    private void estilizarBotaoDialogo(
            Alert alerta,
            ButtonType tipo,
            boolean principal
    ) {
        Button botao =
                (Button) alerta.getDialogPane().lookupButton(tipo);
        if (botao == null) {
            return;
        }

        String corNormal = principal ? "#f2c94c" : "#374151";
        String corHover = principal ? "#ffdc69" : "#4b5563";
        String corTexto = principal ? "#1f2937" : "white";
        String estiloNormal =
                "-fx-background-color: " + corNormal + ";"
                        + "-fx-text-fill: " + corTexto + ";"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 15;"
                        + "-fx-padding: 9 22 9 22;"
                        + "-fx-background-radius: 8;";
        String estiloHover =
                "-fx-background-color: " + corHover + ";"
                        + "-fx-text-fill: " + corTexto + ";"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 15;"
                        + "-fx-padding: 9 22 9 22;"
                        + "-fx-background-radius: 8;";

        botao.setStyle(estiloNormal);
        botao.setCursor(Cursor.HAND);
        botao.setOnMouseEntered(evento ->
                botao.setStyle(estiloHover)
        );
        botao.setOnMouseExited(evento ->
                botao.setStyle(estiloNormal)
        );
    }

    @Override
    public void exibirInicioNovaRodada(
            int rodada,
            Player jogadorInicial,
            String nomeRegra
    ) {
        exibirMensagem(
                "Rodada " + rodada + ": regra " + nomeRegra
                        + " iniciou. " + jogadorInicial.getNome()
                        + " começa."
        );
    }

    @Override
    public void atualizarEstado(Game game, Player jogadorAtual) {
        turnoAtual = "Vez de " + jogadorAtual.getNome();
        BorderPane raiz = criarTelaJogo(game, jogadorAtual);
        Scene cena = stage.getScene();
        if (cena == null) {
            cena = new Scene(raiz, 1200, 900);
            stage.setScene(cena);
        } else {
            cena.setRoot(raiz);
        }
    }

    private BorderPane criarTelaJogo(Game game, Player jogadorAtual) {
        turnoLabel = new Label(turnoAtual);
        turnoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        turnoLabel.setTextFill(Color.web("#f2c94c"));

        statusLabel = new Label(statusAtual);
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        statusLabel.setTextFill(Color.WHITE);

        Label titulo = new Label("TRIPLE TRIAD");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 38));
        titulo.setTextFill(Color.web("#f2c94c"));

        VBox topo = new VBox(12, titulo, turnoLabel, statusLabel);
        topo.setAlignment(Pos.CENTER);
        topo.setPadding(new Insets(18));

        Button reiniciar = new Button("Reiniciar");
        reiniciar.setOnAction(evento -> reiniciarPartida());
        reiniciar.setStyle(
                "-fx-font-size: 16;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 8 18 8 18;"
        );
        Button voltarInicio = new Button("Voltar ao início");
        voltarInicio.setOnAction(evento ->
                stage.setScene(criarCenaConfiguracao())
        );
        voltarInicio.setStyle(
                "-fx-font-size: 16;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 8 18 8 18;"
        );
        HBox controles = new HBox(12, reiniciar, voltarInicio);
        controles.setAlignment(Pos.CENTER);
        topo.getChildren().add(controles);

        GridPane tabuleiro = criarTabuleiro(game, jogadorAtual);
        VBox maoAtual = criarPainelMao(jogadorAtual, true);
        Player oponente = jogadorAtual == game.getJogador1()
                ? game.getJogador2()
                : game.getJogador1();
        boolean mostrarOponente = game.getRegrasAtivas().stream()
                .anyMatch(regra ->
                        regra.podeExibirMaoDoOponente(
                                game, jogadorAtual
                        ));
        VBox maoOponente = mostrarOponente
                ? criarPainelMao(oponente, false)
                : criarPainelOculto(oponente);

        BorderPane raiz = new BorderPane();
        raiz.setTop(topo);
        raiz.setCenter(tabuleiro);
        raiz.setLeft(maoAtual);
        raiz.setRight(maoOponente);
        raiz.setStyle("-fx-background-color: #111827;");
        BorderPane.setMargin(maoAtual, new Insets(12));
        BorderPane.setMargin(maoOponente, new Insets(12));
        return raiz;
    }

    private void reiniciarPartida() {
        iniciarPartida(
                allOpenAtiva,
                swapAtivo,
                plusAtivo,
                suddenDeathAtivo
        );
    }

    private GridPane criarTabuleiro(Game game, Player jogadorAtual) {
        GridPane grade = new GridPane();
        grade.setHgap(8);
        grade.setVgap(8);
        grade.setAlignment(Pos.CENTER);

        Board tabuleiro = game.getTabuleiro();
        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 3; coluna++) {
                Card carta = tabuleiro.getCell(linha, coluna).getCarta();
                Button celula = criarCelula(
                        game,
                        jogadorAtual,
                        linha,
                        coluna,
                        carta
                );
                grade.add(celula, coluna, linha);
            }
        }
        return grade;
    }

    private Button criarCelula(
            Game game,
            Player jogadorAtual,
            int linha,
            int coluna,
            Card carta
    ) {
        Button celula = new Button();
        celula.setMinSize(150, 200);
        celula.setPrefSize(150, 200);
        celula.setStyle(
                "-fx-background-color: #1f2937;"
                        + "-fx-border-color: #4b5563;"
                        + "-fx-border-width: 2;"
        );

        if (carta == null) {
            Label vazio = new Label("Vazio");
            vazio.setTextFill(Color.web("#9ca3af"));
            celula.setGraphic(vazio);
            celula.setOnAction(evento -> {
                if (cartaSelecionada == null) {
                    exibirMensagem(
                            "Selecione uma carta antes de escolher uma célula."
                    );
                    return;
                }
                boolean sucesso = controller.jogarCarta(
                        cartaSelecionada,
                        new Position(linha, coluna)
                );
                if (sucesso) {
                    cartaSelecionada = null;
                    atualizarEstado(
                            controller.getGame(),
                            controller.getJogadorAtual()
                    );
                } else {
                    exibirMensagem("Jogada inválida.");
                }
            });
        } else {
            celula.setGraphic(criarVisualCarta(carta, 150, 200));
            celula.setDisable(true);
        }
        return celula;
    }

    private VBox criarPainelMao(Player jogador, boolean clicavel) {
        Label rotulo = new Label(
                jogador.getNome() + ": " + jogador.getPontos() + " pontos"
        );
        rotulo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        rotulo.setTextFill(Color.WHITE);

        VBox cartas = new VBox(8);
        cartas.setAlignment(Pos.CENTER);
        for (Card carta : jogador.getMao()) {
            cartas.getChildren().add(
                    criarBotaoCarta(carta, clicavel)
            );
        }
        if (jogador.getMao().isEmpty()) {
            Label vazia = new Label("(sem cartas)");
            vazia.setTextFill(Color.web("#9ca3af"));
            cartas.getChildren().add(vazia);
        }

        VBox painel = new VBox(10, rotulo, cartas);
        painel.setAlignment(Pos.CENTER);
        painel.setPadding(new Insets(8));
        return painel;
    }

    private VBox criarPainelOculto(Player jogador) {
        Label titulo = new Label(
                jogador.getNome() + ": " + jogador.getPontos() + " pontos"
        );
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titulo.setTextFill(Color.WHITE);
        Label oculto = new Label("Oculta");
        oculto.setTextFill(Color.web("#9ca3af"));
        VBox painel = new VBox(10, titulo, oculto);
        painel.setAlignment(Pos.CENTER);
        painel.setPadding(new Insets(12));
        return painel;
    }

    private Button criarBotaoCarta(Card carta, boolean clicavel) {
        Button botao = new Button();
        botao.setGraphic(criarVisualCarta(carta, 95, 130));
        botao.setMinSize(103, 138);
        botao.setPrefSize(103, 138);
        botao.setStyle("-fx-background-color: transparent;");

        if (carta == cartaSelecionada) {
            botao.setStyle(
                    "-fx-background-color: transparent;"
                            + "-fx-border-color: #f2c94c;"
                            + "-fx-border-width: 4;"
            );
        }

        if (clicavel) {
            botao.setOnAction(evento -> {
                cartaSelecionada = carta;
                exibirMensagem(
                        carta.getNome() + " selecionada. Escolha uma célula."
                );
                atualizarEstado(
                        controller.getGame(),
                        controller.getJogadorAtual()
                );
            });
        } else {
            botao.setDisable(true);
        }
        return botao;
    }

    private StackPane criarVisualCarta(
            Card carta,
            double largura,
            double altura
    ) {
        ImageView imagem = new ImageView(carregarImagem(carta));
        imagem.setFitWidth(largura);
        imagem.setFitHeight(altura);
        imagem.setPreserveRatio(false);
        imagem.setSmooth(true);

        Label topo = criarRotulo(
                Card.formatarValor(carta.getValor(Direction.TOP))
        );
        Label esquerda = criarRotulo(
                Card.formatarValor(carta.getValor(Direction.LEFT))
        );
        Label direita = criarRotulo(
                Card.formatarValor(carta.getValor(Direction.RIGHT))
        );
        Label baixo = criarRotulo(
                Card.formatarValor(carta.getValor(Direction.BOTTOM))
        );
        Label nome = criarRotulo(
                carta.getNome(),
                largura < 100 ? 10 : 16
        );
        nome.setWrapText(true);
        nome.setMaxWidth(largura - 12);

        StackPane visual = new StackPane(
                imagem, topo, esquerda, direita, baixo, nome
        );
        StackPane.setAlignment(topo, Pos.TOP_CENTER);
        StackPane.setAlignment(esquerda, Pos.CENTER_LEFT);
        StackPane.setAlignment(direita, Pos.CENTER_RIGHT);
        StackPane.setAlignment(baixo, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(nome, Pos.BOTTOM_LEFT);
        StackPane.setMargin(nome, new Insets(0, 0, 24, 6));

        String corDono = carta.getDono() != null
                && carta.getDono().getId() == 1
                ? "#3b82f6"
                : "#ef4444";
        visual.setStyle(
                "-fx-border-color: " + corDono + ";"
                        + "-fx-border-width: 4;"
                        + "-fx-background-color: #111827;"
        );
        visual.setPrefSize(largura, altura);
        return visual;
    }

    private Label criarRotulo(String texto) {
        return criarRotulo(texto, 16);
    }

    private Label criarRotulo(String texto, double tamanhoFonte) {
        Label rotulo = new Label(texto);
        rotulo.setTextFill(Color.WHITE);
        rotulo.setFont(Font.font("Arial", FontWeight.BOLD, tamanhoFonte));
        rotulo.setStyle(
                "-fx-background-color: rgba(0,0,0,0.75);"
                        + "-fx-padding: 2 5 2 5;"
        );
        return rotulo;
    }

    private Image carregarImagem(Card carta) {
        try {
            int numero = Integer.parseInt(carta.getId());
            String nomeArquivo = String.format("%03d.png", numero);
            URL recurso = getClass().getResource(
                    "/assets/cards/" + nomeArquivo
            );
            if (recurso == null) {
                throw new IllegalStateException(
                        "Imagem da carta não encontrada: " + nomeArquivo
                );
            }
            return new Image(recurso.toExternalForm());
        } catch (NumberFormatException excecao) {
            throw new IllegalArgumentException(
                    "ID inválido para a imagem da carta: " + carta.getId(),
                    excecao
            );
        }
    }
}
