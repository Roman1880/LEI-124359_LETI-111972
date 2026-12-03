package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

/**
 * Representa uma caixa no tabuleiro.
 * O seu comportamento varia consoante as regras ativas (BOX IS STOP, BOX IS MOVE)
 * e pode tapar buracos (Hole) tornando-se fixa e transponivel.
 */
public class Box extends GameObject implements Pushable {

    private static boolean movableRule = false;
    private static boolean stopRule = false;

    private boolean inHole;

    /**
     * Construtor da caixa.
     *
     * @param position Posicao inicial na grelha
     */
    public Box(Point2D position) {
        super(position, "box", 15);
        this.inHole = false;
    }

    /**
     * Atualiza as regras ativas para todas as caixas no nivel.
     *
     * @param isMove true se BOX IS MOVE estiver ativo
     * @param isStop true se BOX IS STOP estiver ativo
     */
    public static void setRules(boolean isMove, boolean isStop) {
        movableRule = isMove;
        stopRule = isStop;
    }

    /**
     * Indica se a caixa ja caiu num buraco.
     *
     * @return true se estiver dentro de um buraco, false caso contrario
     */
    public boolean isInHole() {
        return inHole;
    }

    /**
     * Define se a caixa esta dentro de um buraco.
     *
     * @param inHole true se tapar um buraco
     */
    public void setInHole(boolean inHole) {
        this.inHole = inHole;
    }

    @Override
    public boolean canBePushed() {
        if (inHole) {
            return false;
        }
        return movableRule;
    }

    @Override
    public boolean isTransposable() {
        if (inHole) {
            return true;
        }
        return !stopRule && !movableRule;
    }

    @Override
    public void onLanded(Room room) {
        Hole openHole = room.findOpenHoleAt(getPosition());
        if (openHole != null) {
            openHole.cover();
            setInHole(true);
        }
    }
}