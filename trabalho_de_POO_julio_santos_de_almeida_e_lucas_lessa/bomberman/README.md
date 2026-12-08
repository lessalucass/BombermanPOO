# BombermanPOO
Trabalho de Programação Orientada a Objetos (UFPel): jogo estilo Bomberman em Java, agora com
interface gráfica (Swing), movimentação em tempo real com threads e ranking por tempo.

## Como compilar e executar
Na pasta `bomberman` (a que contém `src` e `mapas`):

```
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

O programa precisa ser executado a partir da pasta `bomberman` para encontrar a pasta `mapas`.
Se a pasta não for encontrada, o jogo gera um mapa aleatório.

## Controles
- Setas ou W A S D: andar
- Espaço ou B: plantar bomba
- P ou Esc: pausar / continuar
- Ctrl+N novo jogo, Ctrl+O carregar, Ctrl+S salvar, Ctrl+R reiniciar, Ctrl+Q sair

## Arquivos externos
| Arquivo | Conteúdo |
|---|---|
| `mapas/facil_*.txt`, `mapas/dificil_*.txt` | mapas carregados ao escolher a dificuldade (sorteia um deles) |
| `ranking.csv` | os 10 menores tempos de conclusão: `nome;tempoMs;dificuldade;mapa;data` |
| `saves/*.sav` | jogos salvos (objeto `Jogo` serializado) |

Legenda dos mapas: `X` parede, `#` caixote, `.` vazio, `P` jogador, `C` inimigo comum,
`R` rastreador, `S` sabotador (ignorado no fácil), `E` saída (opcional; fica embaixo de um caixote).
Todas as linhas de um mapa precisam ter o mesmo tamanho. Para criar um mapa novo basta
colocar um arquivo `facil_3.txt` ou `dificil_3.txt` na pasta.

## Threads
| Classe | Uma por... | O que faz |
|---|---|---|
| `PatrulhaInimigo` | inimigo | dorme `inimigo.getIntervalo()` ms e dá um passo (cada tipo tem uma velocidade) |
| `TemporizadorBomba` | bomba | desconta o tempo do fusível a cada 100 ms e explode a bomba quando chega a 0 (5 s) |
| `RelogioJogo` | partida | conta o tempo do ranking, apaga o fogo e pede para a tela ser redesenhada |

Todas as threads mexem no mesmo tabuleiro, então os métodos da classe `Jogo` que o acessam são
`synchronized` (só uma thread entra por vez). O `PainelTabuleiro` desenha dentro de
`synchronized (jogo)` e as threads avisam a janela pela interface `OuvinteJogo`, que usa
`SwingUtilities.invokeLater` para alterar a tela pela thread do Swing.
Ao pausar, as threads continuam vivas mas não movem inimigos nem descontam o tempo das bombas.
Ao sair ou terminar a partida, todas as threads recebem `interrupt()` e terminam.

A versão anterior (terminal, por turnos) está em `../bomberman_versao_terminal`.
