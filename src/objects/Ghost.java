package objects;

import java.util.List;

import pt.iscte.poo.game.MovementManager;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.game.RuleManager;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Representa o fantasma no jogo. Move-se na direcao oposta a do jogador,
 * atravessa paredes e empurra objetos em seguranca.
 */
public class Ghost extends GameObject {

    /**
     * Construtor do fantasma.
     *
     * @param position Posicao inicial na grelha
     */
    public Ghost(Point2D position) {
        super(position, "ghost-d", 20);
    }

    /**
     * Move o fantasma na direcao oposta a do jogador e atualiza a imagem.
     *
     * @param room Sala atual
     * @param ruleManager Gestor de regras ativas
     * @param movementManager Gestor de grelha e empurroes
     * @param playerDirection Direcao do movimento do jogador
     */
    public void move(Room room, RuleManager ruleManager, MovementManager movementManager, Direction playerDirection) {
        Direction oppositeDir = playerDirection.opposite();
        setName("ghost-" + oppositeDir.name().toLowerCase().charAt(0));
        Point2D newPos = getPosition().plus(oppositeDir.asVector());
        if (canMoveTo(room, ruleManager, movementManager, newPos, oppositeDir)) {
            setPosition(newPos);
        }
    }

    /**
     * Verifica se este fantasma pode mover-se para a posicao indicada,
     * atravessando paredes e Baba, e empurrando objetos Pushable.
     */
    public boolean canMoveTo(Room room, RuleManager ruleManager, MovementManager movementManager,
                             Point2D position, Direction ghostDir) {
        if (!movementManager.isWithinBounds(room, position)) {
            return false;
        }

        List<ImageTile> tilesAtPos = movementManager.getTilesAt(room, position);

        for (ImageTile tile : tilesAtPos) {
            if (tile instanceof Pushable) {
                Pushable pushable = (Pushable) tile;
                if (pushable.canBePushed()) {
                    Point2D nextPos = position.plus(ghostDir.asVector());
                    if (!movementManager.canPushInto(room, ruleManager, nextPos, pushable, ghostDir)) {
                        return false;
                    }
                    pushable.push(ghostDir);
                    movementManager.handlePushedObjectLanding(room, (GameObject) pushable);
                    return true;
                }
            }
        }

        if (ruleManager.isStopPosition(room, position)) {
            return false;
        }

        for (ImageTile tile : tilesAtPos) {
            if (tile instanceof Wall || tile instanceof CrackedWall
                    || tile instanceof Ghost || tile instanceof Baba) {
                continue;
            }
            if (tile instanceof GameObject && !((GameObject) tile).isTransposable()) {
                return false;
            }
        }

        return true;
    }

    /**
     * Objetos empurrados pelo jogador atravessam o fantasma.
     *
     * @return true sempre
     */
    @Override
    public boolean isTransposable() {
        return true;
    }
}
