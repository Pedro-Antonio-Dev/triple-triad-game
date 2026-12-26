# Triple Triad

Jogo para dois participantes, implementado em Java 21 com interface gráfica
JavaFX. O fluxo terminal continua disponível para demonstração e testes.

## Compilar e executar

No PowerShell, a partir da pasta `game`, configure o caminho da pasta `lib` do
JavaFX SDK 21 e execute:

```powershell
Set-Location game
$env:JAVAFX_LIB = "C:\caminho\para\javafx-sdk-21\lib"
New-Item -ItemType Directory -Force out | Out-Null
javac --module-path $env:JAVAFX_LIB --add-modules javafx.controls `
  -encoding UTF-8 -d out `
  (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
New-Item -ItemType Directory -Force out/assets/cards | Out-Null
Copy-Item -Path src/assets/cards/* -Destination out/assets/cards -Recurse -Force
java --module-path $env:JAVAFX_LIB --add-modules javafx.controls -cp out Main
```

Na tela inicial, marque as regras adicionais desejadas e clique em
**Iniciar partida**. Selecione uma carta da mão e depois uma célula vazia do
tabuleiro. As células ocupadas ficam bloqueadas. O placar, o turno, as mãos
visíveis e o resultado são atualizados pelos eventos da interface. Cada partida
seleciona aleatoriamente 10 cartas entre as 22 artes disponíveis, usando os
nomes, valores direcionais e elementos oficiais dessas cartas. O botão
**Reiniciar** começa uma nova partida com as mesmas regras.
Quando Swap é utilizado, uma caixa mostra as duas cartas trocadas com suas
imagens. As outras regras também exibem aviso no painel de status durante a
partida. A pontuação aparece acima da mão de cada jogador.

O botão **Voltar ao início** está disponível durante a partida e no resultado
final. Ele retorna ao menu de ativação das regras.

Para executar o fluxo antigo no terminal:

```powershell
java -cp out TerminalMain
```

Nesse fluxo, responda `s` ou `n` para ativar cada regra adicional. Escolha uma
carta pelo número e indique a linha e a coluna de uma célula vazia, usando
posições de 0 a 2.

## Regras básicas

- Dois jogadores recebem cinco cartas cada; cada carta tem quatro valores de
  lado, de 0 a 10, com 10 exibido como `A`.
- Em turnos alternados, cada jogador coloca uma carta em uma célula vazia do
  tabuleiro 3×3.
- Uma carta adversária adjacente é capturada quando o lado correspondente da
  carta recém-colocada tem valor maior.
- A partida termina quando as nove células estão preenchidas. Vence quem
  controlar mais cartas no tabuleiro.
- Cada jogador começa com cinco pontos. Capturar uma carta concede um ponto ao
  capturador e remove um ponto do dono anterior; a soma permanece 10.

## Regras adicionais

As quatro regras podem ser ativadas ou desativadas individualmente no início:

- **All Open:** exibe as mãos de ambos os jogadores em cada turno.
- **Swap:** troca uma carta aleatória entre as mãos no início da partida e
  informa quais cartas foram trocadas.
- **Plus:** quando duas ou mais somas de lados adjacentes são iguais, captura
  os vizinhos dessas somas; a regra pode capturar mesmo quando a comparação
  normal não venceria.
- **Sudden Death:** em caso de empate no controle do tabuleiro, inicia uma nova
  rodada com as cartas controladas por cada jogador como suas novas mãos e
  limpa o tabuleiro. O primeiro jogador alterna entre rodadas.

O documento da disciplina não define um limite de rodadas para Sudden Death.
Os pontos são acumulados entre rodadas e sua soma permanece 10; por isso, após
o descarte das cartas que ficaram nas mãos no fim de uma rodada, a pontuação
acumulada não representa apenas as cartas da rodada atual.
