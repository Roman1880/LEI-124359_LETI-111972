package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.File;

import objects.Baba;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Motor principal do jogo (Singleton) que coordena o ciclo de jogo,
 * o carregamento de niveis e a atualizacao da interface grafica.
 */
public class GameEngine implements Observer {

    private static final GameEngine INSTANCE = new GameEngine();
    private static final String ROOMS_DIRECTORY = "rooms";

    private final RuleManager ruleManager = new RuleManager();
    private final MovementManager movementManager = new MovementManager();
    private final BombManager bombManager = new BombManager();
    private final InteractionManager interactionManager = new InteractionManager();

    private Room currentRoom;
    private int currentLevel = 0;
    private int movesCount = 0;
    private int lastTickProcessed = 0;
    private boolean gameWon = false;
    private final Top10Manager top10Manager = new Top10Manager();
    private int totalMoves = 0;
    private long gameStartMillis = System.currentTimeMillis();

    /**
     * Construtor privado do GameEngine (padrao Singleton).
     */
    private GameEngine() {
        gameStartMillis = System.currentTimeMillis();
        totalMoves = 0;
        loadLevel(currentLevel);
    }


    /**
     * Retorna a instancia unica do GameEngine.
     *
     * @return Instancia do GameEngine
     */
    public static GameEngine getInstance() {
        return INSTANCE;
    }

    /**
     * Carrega o nivel correspondente ao indice indicado.
     *
     * @param level Indice do nivel a carregar
     */
    private void loadLevel(int level) {
        File roomFile = new File(ROOMS_DIRECTORY + "/room" + level + ".txt");
        if (!roomFile.exists()) {
            gameWon = true;
            long elapsedSeconds = Math.max(0L, (System.currentTimeMillis() - gameStartMillis) / 1000L);
            top10Manager.addScore("Jogador", totalMoves, elapsedSeconds);
            System.out.println(top10Manager.formatTop10());
            ImageGUI.getInstance().setStatusMessage("Parabens! Completou todos os niveis!");
            return;
        }
        gameWon = false;
        movesCount = 0;
        currentRoom = Room.readRoom(roomFile);
        ruleManager.updateRules(currentRoom);
        updateGUI();
        updateStatusBar();
    }

    /**
     * Reinicia o nivel atual.
     */
    public void restartLevel() {
        loadLevel(currentLevel);
    }

    /**
     * Metodo chamado pela GUI sempre que ocorre uma acao do jogador ou passa um tick.
     *
     * @param source Objeto observado que gerou a notificacao
     */
    @Override
    public void update(Observed source) {
        if (gameWon) {
            return;
        }

        if (ImageGUI.getInstance().wasKeyPressed()) {
            int k = ImageGUI.getInstance().keyPressed();

            if (k == KeyEvent.VK_R) {
                restartLevel();
                return;
            }

            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN) {
                handlePlayerTurn(Direction.directionFor(k));
            }
        }

        int t = ImageGUI.getInstance().getTicks();
        boolean tickChanged = false;
        while (lastTickProcessed < t) {
            lastTickProcessed++;
            if (currentRoom != null) {
                tickChanged = true;
                if (bombManager.processTick(currentRoom)) {
                    restartLevel();
                    return;
                }
            }
        }

        if (tickChanged && currentRoom != null) {
            ruleManager.updateRules(currentRoom);
            updateGUI();
        }

        ImageGUI.getInstance().update();
    }

    /**
     * Processa um turno completo apos o jogador pressionar uma tecla de direcao.
     *
     * @param d Direcao escolhida pelo jogador
     */
    private void handlePlayerTurn(Direction d) {
        Baba player = getPlayer();
        if (player == null) {
            return;
        }

        Point2D previousPos = player.getPosition();
        player.move(d);
        if (!player.getPosition().equals(previousPos)) {
            movesCount++;
            totalMoves++;
        }

        ruleManager.updateRules(currentRoom);
        if (handleInteractionOutcome()) {
            return;
        }

        movementManager.moveGhosts(currentRoom,ruleManager, d);
        ruleManager.updateRules(currentRoom);
        if (handleInteractionOutcome()) {
            return;
        }

        updateGUI();
        updateStatusBar();
    }

    /**
     * Avalia o resultado das interacoes e avanca ou reinicia o nivel se necessario.
     *
     * @return true se o nivel foi reiniciado ou avancado, false caso contrario
     */
    private boolean handleInteractionOutcome() {
        InteractionManager.Result result = interactionManager.checkInteractions(currentRoom, ruleManager);
        if (result == InteractionManager.Result.PLAYER_DIED) {
            restartLevel();
            return true;
        }
        if (result == InteractionManager.Result.LEVEL_WON) {
            currentLevel++;
            loadLevel(currentLevel);
            return true;
        }
        return false;
    }

    /**
     * Atualiza as imagens apresentadas na janela grafica.
     */
    public void updateGUI() {
        if (currentRoom != null) {
            ImageGUI.getInstance().clearImages();
            ImageGUI.getInstance().addImages(currentRoom.getObjects());
        }
    }

    /**
     * Atualiza a barra de estado superior com o nivel atual e o numero de passos.
     */
    private void updateStatusBar() {
        ImageGUI.getInstance().setStatusMessage("Nivel: " + currentLevel + " | Passos: " + movesCount);
    }

    /**
     * Retorna a referencia para o jogador (Baba) na sala atual.
     *
     * @return Objeto Baba
     */
    public Baba getPlayer() {
        return currentRoom != null ? currentRoom.getPlayer() : null;
    }

    /**
     * Verifica se o jogador se pode mover para a posicao indicada na direcao dada.
     *
     * @param position Posicao de destino
     * @param d Direcao do movimento
     * @return true se o movimento for possivel, false caso contrario
     */
    public boolean canMoveTo(Point2D position, Direction d) {
        return movementManager.canMoveTo(currentRoom, ruleManager, position, d);
    }

    /**
     * Verifica se o fantasma se pode mover para a posicao indicada na direcao dada.
     *
     * @param position Posicao de destino
     * @param ghostDir Direcao do movimento do fantasma
     * @return true se o fantasma puder mover-se, false caso contrario
     */
    public boolean canGhostMoveTo(Point2D position, Direction ghostDir) {
        return movementManager.canGhostMoveTo(currentRoom, ruleManager, position, ghostDir);
    }
}