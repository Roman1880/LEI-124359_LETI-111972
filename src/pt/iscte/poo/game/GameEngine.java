package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import objects.Acid;
import objects.Baba;
import objects.Bomb;
import objects.Box;
import objects.CrackedWall;
import objects.GameObject;
import objects.Ghost;
import objects.Hole;
import objects.Pushable;
import objects.Wall;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Motor principal do jogo (Singleton) que gere o ciclo de jogo,
 * o movimento da personagem e a mudanca de niveis.
 */
public class GameEngine implements Observer {

    private static final String ROOMS_DIRECTORY = "rooms";
    private static GameEngine INSTANCE = new GameEngine();

    private final RuleManager ruleManager = new RuleManager();
    private Room currentRoom;
    private int currentLevel = 0;
    private int lastTickProcessed = 0;
    private boolean gameFinished = false;

    // Contador de movimentos feitos no nivel atual
    private int moveCount = 0;

    // Tick em que o nivel atual comecou, para calcular o tempo decorrido
    private int levelStartTick = 0;

    // Numero aproximado de ticks por segundo
    private static final int TICKS_PER_SECOND = 4;

    /**
     * Construtor privado do Singleton GameEngine.
     * Carrega o primeiro nivel ao iniciar o jogo.
     */
    private GameEngine() {
        loadLevel(currentLevel);
    }

    /**
     * Devolve a unica instancia de GameEngine.
     *
     * @return Instancia de GameEngine
     */
    public static GameEngine getInstance() {
        return INSTANCE;
    }

    /**
     * Carrega o nivel correspondente ao indice indicado.
     * Se nao existirem mais ficheiros de nivel, termina o jogo com vitoria.
     *
     * @param level Numero do nivel a carregar (ex: 0 para room0.txt)
     */
    private void loadLevel(int level) {
        File roomFile = new File(ROOMS_DIRECTORY + "/room" + level + ".txt");
        if (roomFile.exists()) {
            currentRoom = Room.readRoom(roomFile);

            // Reinicia os contadores do nivel e atualiza a barra superior
            moveCount = 0;
            levelStartTick = lastTickProcessed;

            ruleManager.updateRules(currentRoom);
            updateGUI();
            updateStatusBar();
        } else {
            gameFinished = true;
            ImageGUI.getInstance().setStatusMessage("Parabens! Jogo concluido!");
        }
    }

    /**
     * Metodo chamado sempre que ocorre um evento na interface grafica (tecla ou tick).
     *
     * @param source Objeto observado que gerou a notificacao
     */
    @Override
    public void update(Observed source) {
        if (ImageGUI.getInstance().wasKeyPressed()) {
            int k = ImageGUI.getInstance().keyPressed();

            if (!gameFinished && k == KeyEvent.VK_R) {
                loadLevel(currentLevel);
            } else if (!gameFinished && (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT
                    || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN)) {
                Direction d = Direction.directionFor(k);

                // Guarda a posicao anterior para saber se a Baba conseguiu mexer-se
                Baba playerBefore = getPlayer();
                Point2D posBefore = (playerBefore != null) ? playerBefore.getPosition() : null;

                handlePlayerMove(d);

                // Verifica morte imediatamente apos o movimento da Baba (evita troca de posicao com Ghost)
                if (checkPlayerDeath()) {
                    loadLevel(currentLevel);
                    updateGUI();
                    ImageGUI.getInstance().update();
                    return;
                }

                // Move todos os fantasmas na direcao oposta a da Baba
                for (ImageTile tile : new ArrayList<>(currentRoom.getObjects())) {
                    if (tile instanceof Ghost ghost) {
                        ghost.move(d);
                    }
                }

                // Incrementa movimentos apenas se a posicao da Baba mudou
                Baba playerAfter = getPlayer();
                if (posBefore != null && playerAfter != null && !playerAfter.getPosition().equals(posBefore)) {
                    moveCount++;
                }

                ruleManager.updateRules(currentRoom);

                // Reinicia o nivel se existirem regras incompativeis ativas em simultaneo
                if (ruleManager.hasRuleConflict()) {
                    loadLevel(currentLevel);
                    updateGUI();
                    ImageGUI.getInstance().update();
                    return;
                }

                // Verifica morte apos o movimento dos fantasmas
                if (checkPlayerDeath()) {
                    loadLevel(currentLevel);
                    updateGUI();
                    ImageGUI.getInstance().update();
                    return;
                }

                checkWinCondition();
                updateGUI();
                updateStatusBar();
            }
        }

        int t = ImageGUI.getInstance().getTicks();
        while (lastTickProcessed < t) {
            processTick();
        }
        ImageGUI.getInstance().update();
    }

    /**
     * Gere o movimento do jogador numa dada direcao, incluindo o empurrao
     * de um objeto Pushable caso possa ser empurrado diretamente e o espaco seguinte esteja livre.
     *
     * @param d Direcao do movimento
     */
    private void handlePlayerMove(Direction d) {
        Baba player = getPlayer();
        if (player == null || currentRoom == null) {
            return;
        }

        Point2D nextPos = player.getPosition().plus(d.asVector());
        if (!isInsideGrid(nextPos)) {
            return;
        }

        Pushable pushableAtNext = currentRoom.findPushableAt(nextPos);
        if (pushableAtNext != null && pushableAtNext.canBePushedDirectly()) {
            Point2D beyondPos = nextPos.plus(d.asVector());
            if (!isInsideGrid(beyondPos) || currentRoom.hasPushableAt(beyondPos) || !canMoveTo(beyondPos)) {
                return;
            }

            if (pushableAtNext instanceof Bomb bomb) {
                bomb.ignite();
            }

            pushableAtNext.push(d);
            handleHoleInteraction(pushableAtNext, beyondPos);
            player.move(d);
            return;
        }

        if (canMoveTo(nextPos)) {
            player.move(d);
        }
    }

    /**
     * Gere a interacao quando um objeto e empurrado para cima de um buraco aberto.
     * Uma caixa tapa o buraco; outros objetos sao destruidos.
     *
     * @param pushedObj Objeto que acabou de ser empurrado
     * @param targetPos Posicao para onde o objeto foi movido
     */
    private void handleHoleInteraction(Pushable pushedObj, Point2D targetPos) {
        Hole openHole = currentRoom.findOpenHoleAt(targetPos);
        if (openHole == null) {
            return;
        }

        if (pushedObj instanceof Box box) {
            openHole.cover();
            box.setInHole(true);
        } else if (pushedObj instanceof GameObject gameObj) {
            currentRoom.removeObject(gameObj);
        }
    }

    /**
     * Verifica se o jogador atingiu uma condicao de vitoria e avanca de nivel.
     */
    private void checkWinCondition() {
        Baba player = getPlayer();
        if (player == null || gameFinished) {
            return;
        }

        if (ruleManager.isWinningPosition(currentRoom, player.getPosition())) {
            currentLevel++;
            loadLevel(currentLevel);
        }
    }

    /**
     * Indica se uma posicao esta dentro da grelha e nao contem nenhum objeto bloqueante.
     *
     * @param position Posicao a verificar
     * @return true se for possivel mover para a posicao, false caso contrario
     */
    public boolean canMoveTo(Point2D position) {
        if (!isInsideGrid(position) || currentRoom == null) {
            return false;
        }

        if (ruleManager.isStopPosition(currentRoom, position)) {
            return false;
        }

        return currentRoom.areObjectsTransposableAt(position);
    }

    /**
     * Verifica se o fantasma pode mover-se para newPos na direcao dir
     * (atravessa paredes, respeita limites e STOP, e empurra objetos Pushable).
     *
     * @param newPos Nova posicao do fantasma
     * @param dir Direcao do movimento do fantasma
     * @return true se o fantasma puder mover-se, false caso contrario
     */
    public boolean canGhostMoveTo(Point2D newPos, Direction dir) {
        if (!isInsideGrid(newPos) || currentRoom == null) {
            return false;
        }

        // Fantasma nao entra em posicoes bloqueadas pela regra STOP
        if (ruleManager.isStopPosition(currentRoom, newPos)) {
            return false;
        }

        // Verifica se existe um objeto empurravel na nova posicao (inclui empurrao indireto como Acid)
        Pushable pushableAtNext = currentRoom.findPushableAt(newPos);
        if (pushableAtNext != null) {
            Point2D beyondPos = newPos.plus(dir.asVector());
            if (!isInsideGrid(beyondPos) || currentRoom.hasPushableAt(beyondPos) || !canMoveTo(beyondPos)) {
                return false;
            }

            if (pushableAtNext instanceof Bomb bomb) {
                bomb.ignite();
            }

            pushableAtNext.push(dir);
            handleHoleInteraction(pushableAtNext, beyondPos);
            return true;
        }

        // Fantasma atravessa paredes normais e partidas
        for (ImageTile tile : currentRoom.getObjects()) {
            if (tile instanceof GameObject obj && obj.getPosition().equals(newPos)) {
                if (obj instanceof Wall || obj instanceof CrackedWall) {
                    continue;
                }
                if (!obj.isTransposable()) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean isInsideGrid(Point2D pos) {
        int width = ImageGUI.getInstance().getGridDimension().width;
        int height = ImageGUI.getInstance().getGridDimension().height;
        return pos.getX() >= 0 && pos.getY() >= 0 && pos.getX() < width && pos.getY() < height;
    }

    /**
     * Processa um tick do jogo: avanca bombas acesas e verifica se a Baba morreu.
     */
    private void processTick() {
        lastTickProcessed++;
        if (currentRoom == null || gameFinished) {
            return;
        }

        boolean bombExploded = handleBombTicks();
        boolean playerDied = checkPlayerDeath();

        // Se a Baba morreu no tick, reinicia o nivel atual; senao, atualiza a GUI se houve explosao
        if (playerDied) {
            loadLevel(currentLevel);
            updateGUI();
        } else if (bombExploded) {
            updateGUI();
        }
    }

    /**
     * Atualiza o temporizador (10 ticks) de todas as bombas que ja foram acesas.
     *
     * @return true se alguma bomba explodiu neste tick
     */
    private boolean handleBombTicks() {
        boolean anyExploded = false;
        List<Bomb> bombsToExplode = new ArrayList<>();

        // Recolhe primeiro as bombas que atingiram 0 ticks para nao alterar a lista durante o ciclo
        for (ImageTile tile : currentRoom.getObjects()) {
            if (tile instanceof Bomb bomb && bomb.isLit()) {
                if (bomb.tick()) {
                    bombsToExplode.add(bomb);
                }
            }
        }

        for (Bomb bomb : bombsToExplode) {
            explodeBomb(bomb);
            anyExploded = true;
        }

        return anyExploded;
    }

    /**
     * Aplica a explosao nas 8 celulas adjacentes e converte Wall em CrackedWall.
     *
     * @param bomb Bomba que explodiu
     */
    private void explodeBomb(Bomb bomb) {
        Point2D center = bomb.getPosition();
        currentRoom.removeObject(bomb);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                // Ignora a propria posicao central da bomba
                if (dx == 0 && dy == 0) {
                    continue;
                }

                Point2D target = new Point2D(center.getX() + dx, center.getY() + dy);
                if (!isInsideGrid(target)) {
                    continue;
                }

                List<GameObject> toRemove = new ArrayList<>();
                boolean hasWall = false;

                for (ImageTile tile : currentRoom.getObjects()) {
                    if (tile instanceof GameObject obj && obj.getPosition().equals(target)) {
                        if (obj instanceof Wall) {
                            hasWall = true;
                            toRemove.add(obj);
                        } else if (!(obj instanceof Baba)) {
                            // Remove objetos destrutiveis na area da explosao
                            toRemove.add(obj);
                        }
                    }
                }

                for (GameObject obj : toRemove) {
                    currentRoom.removeObject(obj);
                }

                // Substitui cada parede atingida por uma CrackedWall na mesma coordenada
                if (hasWall) {
                    currentRoom.addObject(new CrackedWall(target));
                }
            }
        }
    }

    /**
     * Verifica se a Baba esta numa condicao mortal (buraco aberto, acido ou ghost).
     *
     * @return true se o jogador morreu, false caso contrario
     */
    private boolean checkPlayerDeath() {
        Baba player = getPlayer();
        if (player == null || currentRoom == null) {
            return false;
        }

        Point2D playerPos = player.getPosition();
        for (ImageTile tile : currentRoom.getObjects()) {
            // Buraco aberto (!isCovered) mata a Baba; buraco tapado por caixa nao mata
            if (tile instanceof Hole hole && !hole.isCovered() && hole.getPosition().equals(playerPos)) {
                return true;
            }
            if ((tile instanceof Acid || tile instanceof Ghost)
                    && ((GameObject) tile).getPosition().equals(playerPos)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Atualiza as imagens apresentadas na interface grafica com os objetos da sala atual.
     */
    public void updateGUI() {
        if (currentRoom != null) {
            ImageGUI.getInstance().clearImages();
            ImageGUI.getInstance().addImages(currentRoom.getObjects());
        }
    }

    /**
     * Atualiza a barra informativa do topo com nivel, movimentos e tempo.
     */
    private void updateStatusBar() {
        if (gameFinished) {
            return;
        }
        int elapsedTicks = Math.max(0, lastTickProcessed - levelStartTick);
        int seconds = elapsedTicks / TICKS_PER_SECOND;
        ImageGUI.getInstance().setStatusMessage(
                "Nivel: " + currentLevel + " | Movimentos: " + moveCount + " | Tempo: " + seconds + "s"
        );
    }

    /**
     * Devolve a instancia do jogador (Baba) da sala atual.
     *
     * @return Objeto Baba atual
     */
    public Baba getPlayer() {
        return currentRoom.getPlayer();
    }
}