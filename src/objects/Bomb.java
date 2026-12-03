package objects;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

/**
 * Representa uma bomba no tabuleiro.
 * Pode ser empurrada, acende o rastilho apenas quando empurrada diretamente pelo jogador
 * e explode apos 10 ticks numa area 3x3.
 */
public class Bomb extends GameObject implements Pushable {

    private static final int FUSE_TICKS = 10;

    private boolean lit;
    private int ticksRemaining;

    /**
     * Construtor da bomba.
     *
     * @param position Posicao inicial na grelha
     */
    public Bomb(Point2D position) {
        super(position, "bomb", 15);
        this.lit = false;
        this.ticksRemaining = FUSE_TICKS;
    }

    /**
     * Acende o rastilho da bomba (chamado apenas quando o jogador a empurra diretamente).
     */
    public void ignite() {
        if (!lit) {
            this.lit = true;
            this.ticksRemaining = FUSE_TICKS;
        }
    }

    /**
     * Indica se o rastilho da bomba ja esta aceso.
     *
     * @return true se estiver acesa, false caso contrario
     */
    public boolean isLit() {
        return lit;
    }

    /**
     * Avanca um tick no temporizador da bomba caso o rastilho esteja aceso.
     *
     * @return true se a bomba atingiu 0 ticks e deve explodir, false caso contrario
     */
    public boolean tick() {
        if (!lit) {
            return false;
        }
        ticksRemaining--;
        return ticksRemaining <= 0;
    }

    /**
     * Executa a explosao desta bomba num raio de 1 celula (area 3x3),
     * transformando Wall em CrackedWall, preservando Dirt e destruindo os restantes objetos.
     *
     * @param room Sala atual onde ocorre a explosao
     * @return true se o jogador estava no raio da explosao, false caso contrario
     */
    public boolean explode(Room room) {
        Point2D center = getPosition();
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

    /**
     * Avanca um tick em todas as bombas ativas da sala e executa as explosoes necessarias.
     *
     * @param room Sala atual
     * @return true se o jogador morreu numa explosao, false caso contrario
     */
    public static boolean processTick(Room room) {
        if (room == null) {
            return false;
        }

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
            if (bomb.explode(room)) {
                playerDied = true;
            }
        }
        return playerDied;
    }
}