# Baba Is You — Projeto POO (CheckPoint 1)

Este projeto foi desenvolvido no âmbito da unidade curricular de **Programação Orientada aos Objetos (POO)**.

## 👥 Autores

- **Roman Havrylenko** — Número: `124359`
- **Carmindo de Severino Delvan** — Número: `111972`

---

## 📌 Descrição do Projeto

Este projeto consiste numa adaptação do jogo **"Baba Is You"**. O objetivo desta primeira fase (CheckPoint 1) é a criação da arquitetura base de classes, a definição da hierarquia dos objetos do jogo e a configuração da interação com o motor gráfico.

---

## 📐 Diagrama de Classes UML (CheckPoint 1)

Abaixo é apresentado o diagrama de classes UML que descreve a estrutura e as relações entre os principais componentes do projeto nesta etapa:

![Diagrama de Classes UML](./POO_UML_1CheckPoint.png)

### Principais Blocos da Arquitetura:
- **`ImageTile`** (`pt.iscte.poo.gui`): Interface para a representação gráfica dos objetos no tabuleiro do jogo.
- **`GameObject`** (`objects`): Classe abstrata base para todas as entidades do jogo (posição, camada de visualização, nome).
- **Entidades do Jogo** (`objects`): 
  - `Baba` — personagem principal com funcionalidade de movimento (`move`).
  - `Dirt`, `Wall`, `CrackedWall`, `Grass` — obstáculos e elementos do ambiente.
- **`GameEngine`** (`pt.iscte.poo.game`): *Singleton* que gere o ciclo do jogo e a atualização do estado.
- **`Point2D` & `Direction`** (`pt.iscte.poo.utils`): Classes auxiliares para manipulação de coordenadas e direções.

---

## 📐 Diagrama de Classes UML (CheckPoint 2)

Abaixo é apresentado o diagrama de classes UML que descreve a estrutura e as relações entre os principais componentes do projeto nesta etapa:

![Diagrama de Classes UML CheckPoint 2](./POO_UML_2CheckPoint.png)

### Principais Blocos e Atualizações da Arquitetura:
- **`ImageTile`** (`pt.iscte.poo.gui`): Interface para a representação gráfica dos objetos no tabuleiro do jogo.
- **`Pushable`** (`objects`): Nova interface implementada pelos elementos que podem ser empurrados pela personagem (`Rock` e os objetos de palavras).
- **`GameObject`** (`objects`): Classe abstrata base para todas as entidades do jogo (posição, camada de visualização, nome e comportamento de colisão).
- **Entidades do Jogo e Palavras** (`objects`): 
  - `Baba` — personagem principal com funcionalidade de movimento (`move`) e interação com objetos empurráveis.
  - `Dirt`, `Wall`, `CrackedWall`, `Grass` — elementos do ambiente e obstáculos.
  - `Rock`, `Box`, `Flag` — objetos interativos do nível (pedra empurrável, caixa com comportamento dinâmico e bandeira de objetivo).
  - `WordBox`, `WordIs`, `WordWin`, `WordStop`, `WordMove` — blocos de palavras empurráveis que permitem alterar as regras do nível (ex.: `BOX IS WIN`).
- **`GameEngine`** (`pt.iscte.poo.game`): *Singleton* que gere o ciclo do jogo, a sala atual, a verificação de regras dinâmicas e o estado de vitória.
- **`Room` & `RoomLoader`** (`pt.iscte.poo.game`): Classes responsáveis por armazenar os objetos de cada nível e efetuar a leitura e construção do mapa a partir dos ficheiros de configuração.
- **`Point2D` & `Direction`** (`pt.iscte.poo.utils`): Classes auxiliares para manipulação de coordenadas e direções.

---

## 📐 Diagrama de Classes UML (CheckPoint 3)

Abaixo é apresentado o diagrama de classes UML que descreve a arquitetura final do projeto, evidenciando a modularização do motor de jogo em gestores especializados e a hierarquia completa de entidades e regras dinâmicas:

![Diagrama de Classes UML](./POO_UML_3CheckPoint.png)

### Principais Blocos da Arquitetura:
- **`ImageTile`** (`pt.iscte.poo.gui`) & **`Observer`** (`pt.iscte.poo.observer`): Interfaces da biblioteca gráfica para a representação visual dos elementos no tabuleiro e receção de eventos de teclado e *ticks*.
- **`GameObject`** & **`Pushable`** (`objects`): Classe abstrata base para todas as entidades do jogo (posição, camada de visualização, nome, transponibilidade) e interface que define o contrato para objetos empurráveis (`push`, `canBePushed`, `canBePushedDirectly`).
- **Entidades do Jogo** (`objects`):
  - `Baba` & `Ghost` — personagem principal controlada pelo jogador e inimigo que se move na direção oposta, atravessando paredes.
  - `Box`, `Rock`, `Acid`, `Bomb`, `Hole` — objetos interativos com mecânicas específicas (empurrão condicional, neutralização mútua entre pedra e ácido, explosões temporizadas em área 3×3 e buracos que podem ser tapados por caixas).
  - `WordObject` (`WordBox`, `WordIs`, `WordWin`, `WordStop`, `WordMove`) — blocos de texto empurráveis que formam regras dinâmicas no tabuleiro.
  - `Flag`, `Dirt`, `Wall`, `CrackedWall`, `Grass` — objetivo padrão e elementos estruturais do ambiente.
- **Motor de Jogo Modularizado** (`pt.iscte.poo.game`):
  - `GameEngine` — *Singleton* coordenador que gere o ciclo principal do jogo, a progressão de níveis, a contagem de movimentos e a atualização da interface.
  - `MovementManager` — responsável pela validação de limites dinâmicos da sala, colisões, empurrão em cadeia e movimentação dos fantasmas.
  - `RuleManager` — analisa o tabuleiro horizontal e verticalmente para ativar regras dinâmicas (`WIN`, `STOP`, `MOVE`) e detetar conflitos.
  - `InteractionManager` (com `Result`) — avalia as condições de vitória ou derrota após cada jogada.
  - `BombManager` — controla a contagem decrescente das bombas ativas e os efeitos das explosões.
  - `Room` & `RoomLoader` — modelam o estado da sala atual e carregam os níveis a partir de ficheiros de texto.
- **`Point2D` & `Direction`** (`pt.iscte.poo.utils`): Classes auxiliares para operações vetoriais, coordenadas e direções na grelha.

## 🛠 Tecnologias

- **Linguagem de Programação:** Java
- **Paradigma:** Programação Orientada aos Objetos (POO)
- **Ferramenta de Modelação UML:** draw.io
