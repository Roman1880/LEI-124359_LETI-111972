package objects;

import java.util.List;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.game.RuleManager;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Representa a personagem principal (Baba).
 */
public class Baba extends GameObject {

    /**
     * Construtor da Baba.
     *
     * @param position Posicao inicial na grelha
     */
    public Baba(Point2D position) {
        super(position, "baba-d", 25);
    }

    /**
     * Move a personagem na direcao especificada e atualiza a imagem.
     *
     * @param room Sala atual
     * @param ruleManager Gestor de regras ativas
     * @param d Direcao do movimento (UP, DOWN, LEFT, RIGHT)
     */
    public void move(Room room, RuleManager ruleManager, Direction d) {
        Point2D newPos = getPosition().plus(d.asVector());
        setName("baba-" + d.name().toLowerCase().charAt(0));
        if (canMoveTo(room, ruleManager, newPos, d)) {
            setPosition(newPos);
        }
    }

    /**
     * Verifica se a Baba se pode mover para a posicao indicada, empurrando
     * objetos Pushable diretamente e acendendo bombas.
     */
    public boolean canMoveTo(Room room, RuleManager ruleManager, Point2D position, Direction d) {
        if (!room.isWithinBounds(position)) {
            return false;
        }

        List<ImageTile> tilesAtPos = room.getTilesAt(position);

        for (ImageTile tile : tilesAtPos) {
            if (tile instanceof Pushable) {
                Pushable pushable = (Pushable) tile;
                if (pushable.canBePushed() && pushable.canBePushedDirectly()) {
                    if (!pushable.tryPush(room, ruleManager, d)) {
                        return false;
                    }
                    if (pushable instanceof Bomb) {
                        ((Bomb) pushable).ignite();
                    }
                    return true;
                }
            }
        }

        if (ruleManager.isStopPosition(room, position)) {
            return false;
        }

        for (ImageTile tile : tilesAtPos) {
            if (tile instanceof GameObject && !((GameObject) tile).isTransposable()) {
                return false;
            }
        }

        return true;
    }
}