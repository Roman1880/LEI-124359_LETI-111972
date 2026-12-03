package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.game.RuleManager;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Representa o acido no jogo. Pode ser empurrado apenas indiretamente,
 * mata o jogador ao contacto direto e derrete pedras.
 */
public class Acid extends GameObject implements Pushable {

    /**
     * Construtor do acido.
     *
     * @param position Posicao inicial na grelha
     */
    public Acid(Point2D position) {
        super(position, "acid", 15);
    }

    /**
     * O acido nao pode ser empurrado diretamente pelo jogador.
     *
     * @return false sempre
     */
    @Override
    public boolean canBePushedDirectly() {
        return false;
    }

    /**
     * O acido e transponivel para que a personagem possa entrar na celula e morrer.
     *
     * @return true sempre
     */
    @Override
    public boolean isTransposable() {
        return true;
    }

    @Override
    public boolean canEnterTile(Room room, RuleManager ruleManager, Point2D targetPos, ImageTile tile, Direction d) {
        if (tile instanceof Rock) {
            return true;
        }
        return Pushable.super.canEnterTile(room, ruleManager, targetPos, tile, d);
    }

    @Override
    public void onLanded(Room room) {
        for (ImageTile tile : room.getTilesAt(getPosition())) {
            if (tile instanceof Rock) {
                room.removeObject(tile);
                room.removeObject(this);
                return;
            }
        }
        Pushable.super.onLanded(room);
    }
}