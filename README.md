# Combo Shift

Jogo de cartas e dados por rondas, feito em Java 21 e JavaFX para Programação
Orientada por Objetos 2026/27. Lança o dado, gasta os pontos de ação a jogar ou
descartar cartas elementares, forma combos e derrota o boss antes de ficares sem
vida. O código implementa o modelo descrito no relatório do projeto.

## Executar

Precisas de um JDK 21. Na pasta do projeto:

```powershell
.\run.bat            # arranca o jogo
.\mvnw.cmd test      # corre os testes
.\mvnw.cmd javadoc:javadoc   # gera o JavaDoc em target/site/apidocs
```

Na primeira execução o Maven e o JavaFX são descarregados (é preciso internet).

## Como se joga

Em cada ronda:

1. **Lançar dado**: o resultado (1 a 6) são os **pontos de ação** da ronda. Não se
   acumulam: o que não gastares perde-se no fim da ronda.
2. Cada carta **jogada ou descartada** gasta 1 ponto de ação. Com 6 pontos podes
   descartar até 6 cartas, ou jogar até 6, ou repartir (por exemplo descartar 2
   e jogar 4). Cada carta descartada é substituída por outra do baralho.
3. **Jogar** ataca o boss com as cartas selecionadas e termina a ronda.
   **Terminar ronda** passa a vez sem atacar. A ronda também termina sozinha se
   os pontos se esgotarem a descartar.
4. Se o boss continuar vivo, contra-ataca e muda de elemento.

A mesa tem sempre 6 cartas, tiradas de um baralho de 36 (6 elementos x valores 1 a 6).
Quando o baralho acaba, o descarte é baralhado e passa a ser o novo baralho.

### Elementos

Água vence Fogo, Fogo vence Erva, Erva vence Pedra, Pedra vence Ar, Ar vence
Trovão e Trovão vence Água. Uma carta com vantagem sobre o elemento do boss causa
x1,5 de dano; com desvantagem ou com o mesmo elemento, causa x0,5. O boss começa
em Água e roda Fogo, Erva, Pedra, Ar, Trovão, Água no fim de cada ronda.

### Dano

```
dano da carta = valor apresentado x fator elemental
dano do ataque = dano do elemento escolhido x combo
```

Se forem jogados elementos diferentes, só causam dano as cartas do elemento com
maior vantagem contra o boss. Se houver empate na vantagem, conta o grupo que
causaria mais dano. Os combos só se aplicam a cartas do mesmo elemento e só se
aplica o maior combo. O arredondamento é feito só no fim:

| Combo | Condição | Multiplicador |
|---|---|---:|
| Par | 2 ou mais cartas com o mesmo valor | x1,2 |
| Mesmo elemento | 2 ou mais cartas do mesmo elemento | x1,3 |
| Trio | 3 ou mais cartas com o mesmo valor | x1,5 |
| Quadra | 4 ou mais cartas com o mesmo valor | x2 |

### Dificuldade

| Nível | Vida do jogador | Vida do boss | Dano das cartas | Contra-ataque do boss | Fator da pontuação |
|---|---:|---:|---:|---:|---:|
| Fácil | 100 | 60 | x1,0 | 16 | x1,0 |
| Normal | 100 | 80 | x1,0 | 16 | x1,0 |
| Difícil | 100 | 100 | x1,0 | 16 | x1,0 |

A dificuldade altera apenas a vida do boss.

### Pontuação e recorde

```
pontuação = (dano total + 5 x vida restante + 10 x rondas poupadas) x fator da dificuldade
```

As rondas poupadas são `10 - ronda em que a partida acabou` (entre 0 e 10). Durante o jogo o ecrã mostra o dano causado; a pontuação final aparece no ecrã de
resultado. O recorde fica em `highscore.txt`. Se o ficheiro faltar, estiver vazio ou estragado,
conta como 0 e o jogo continua normalmente.

## Arquitetura

```text
src/main/java/
  Main.java              ponto de entrada (só arranca o JavaFX)
  model/                 dados e estado: Combatant, Player, Boss, Card, AttackCard,
                         Element, Difficulty, Fase, ComboRule, Score, GameState
  service/               regras: DeckService, DiceService, CombatService,
                         ScoreService, GameEngine
  exception/             InvalidMoveException
  controller/            ScreenManager, MenuController, BattleController, ResultController
src/main/resources/      main-menu.fxml, battle.fxml, result.fxml, style.css
src/test/java/           testes JUnit 5 (service e model)
```

Fluxo de uma ação: o utilizador clica, o controller pede a operação ao
`GameEngine`, o motor usa os serviços e altera o `GameState`, e o controller
atualiza a vista a partir do estado. Os controllers nunca calculam dano.

Conceitos de POO usados: herança e polimorfismo (`Combatant` com
`Player`/`Boss`, e `Card` com `AttackCard`), encapsulamento (atributos privados
e validação), enumerações com regras (`Element`, `Difficulty`) e exceção própria
(`InvalidMoveException`). Os diagramas PlantUML estão em
[README2.md](./README2.md) (model) e [README3.md](./README3.md) (service e controller).
