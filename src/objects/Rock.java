package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.game.RuleManager;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Representa uma pedra.
 */
public class Rock extends GameObject implements Pushable {

    public Rock(Point2D position) {
        super(position, "rock", 15);
    }

    @Override
    public boolean canEnterTile(Room room, RuleManager ruleManager, Point2D targetPos, ImageTile tile, Direction d) {
        if (tile instanceof Acid) {
            return true;
        }
        return Pushable.super.canEnterTile(room, ruleManager, targetPos, tile, d);
    }

    @Override
    public void onLanded(Room room) {
        for (ImageTile tile : room.getTilesAt(getPosition())) {
            if (tile instanceof Acid) {
                room.removeObject(tile);
                room.removeObject(this);
                return;
            }
        }
        Pushable.super.onLanded(room);
    }
}