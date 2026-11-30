package pt.iscte.poo.game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import objects.Baba;
import objects.Bomb;
import objects.CrackedWall;
import objects.Dirt;
import objects.Wall;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

/**
 * Gere o temporizador e as explosoes das bombas ativas na sala.
 */
public class BombManager {

    /**
     * Avanca um tick nas bombas ativas e executa as explosoes necessarias.
     *
     * @param room Sala atual
     * @return true se o jogador morreu numa explosao, false caso contrario
     */
    public boolean processTick(Room room) {
        List<Bomb> explodingBombs = new ArrayList<>();
        for (ImageTile tile : room.getObjects()) {
            if (tile instanceof Bomb) {
                Bomb bomb = (Bomb) tile;
                if (bomb.tick()) {
                    explodingBombs.add(bomb);
                }
            }
        }

        boolean playerDied = false;
        for (Bomb bomb : explodingBombs) {
            if (explodeBomb(room, bomb)) {
                playerDied = true;
            }
        }
        return playerDied;
    }

    /**
     * Executa a explosao de uma bomba num raio de 1 celula (area 3x3).
     *
     * @param room Sala atual
     * @param bomb Bomba que explodiu
     * @return true se o jogador estava no raio da explosao, false caso contrario
     */
    private boolean explodeBomb(Room room, Bomb bomb) {
        Point2D center = bomb.getPosition();
        List<ImageTile> objects = room.getObjects();
        List<ImageTile> toAdd = new ArrayList<>();
        boolean playerDied = false;

        Iterator<ImageTile> it = objects.iterator();
        while (it.hasNext()) {
            ImageTile tile = it.next();
            Point2D pos = tile.getPosition();

            if (Math.abs(pos.getX() - center.getX()) <= 1 && Math.abs(pos.getY() - center.getY()) <= 1) {
                if (tile instanceof Dirt) {
                    continue;
                }
                if (tile instanceof Wall) {
                    it.remove();
                    toAdd.add(new CrackedWall(pos));
                } else {
                    if (tile instanceof Baba) {
                        playerDied = true;
                    }
                    it.remove();
                }
            }
        }

        objects.addAll(toAdd);
        return playerDied;
    }
}