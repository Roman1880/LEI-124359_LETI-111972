package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.game.RuleManager;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Interface que identifica os objetos que podem ser empurrados pela personagem.
 */
public interface Pushable {

    /**
     * Indica se o objeto pode ser empurrado no estado atual do jogo.
     *
     * @return true se puder ser empurrado, false caso contrario
     */
    default boolean canBePushed() {
        return true;
    }

    /**
     * Indica se o objeto pode ser empurrado diretamente pela personagem.
     *
     * @return true se puder ser empurrado diretamente, false caso contrario
     */
    default boolean canBePushedDirectly() {
        return true;
    }

    /**
     * Empurra o objeto uma unidade na direcao indicada.
     *
     * @param d Direcao do movimento
     */
    default void push(Direction d) {
        if (this instanceof GameObject) {
            GameObject obj = (GameObject) this;
            obj.setPosition(obj.getPosition().plus(d.asVector()));
        }
    }

    /**
     * Tenta empurrar este objeto uma celula na direcao indicada, verificando
     * colisoes no destino e aplicando os efeitos de aterragem.
     *
     * @param room Sala atual
     * @param ruleManager Gestor de regras ativas
     * @param d Direcao do empurrao
     * @return true se o objeto foi empurrado com sucesso, false caso contrario
     */
    default boolean tryPush(Room room, RuleManager ruleManager, Direction d) {
        if (!(this instanceof GameObject)) {
            return false;
        }
        GameObject self = (GameObject) this;
        Point2D targetPos = self.getPosition().plus(d.asVector());

        if (!room.isWithinBounds(targetPos)) {
            return false;
        }

        for (ImageTile tile : room.getTilesAt(targetPos)) {
            if (!canEnterTile(room, ruleManager, targetPos, tile, d)) {
                return false;
            }
        }

        push(d);
        onLanded(room);
        return true;
    }

    /**
     * Verifica se este objeto empurrado pode entrar numa celula ocupada pelo tile indicado.
     */
    default boolean canEnterTile(Room room, RuleManager ruleManager, Point2D targetPos, ImageTile tile, Direction d) {
        if (tile instanceof Acid) {
            return ((Acid) tile).tryPush(room, ruleManager, d);
        }
        if (ruleManager.isStopPosition(room, targetPos)) {
            return false;
        }
        if (tile instanceof GameObject && !((GameObject) tile).isTransposable()) {
            return false;
        }
        return true;
    }

    /**
     * Trata os efeitos imediatos apos este objeto ser empurrado para uma nova celula.
     *
     * @param room Sala atual
     */
    default void onLanded(Room room) {
        if (!(this instanceof GameObject)) {
            return;
        }
        GameObject self = (GameObject) this;
        Hole openHole = room.findOpenHoleAt(self.getPosition());
        if (openHole != null) {
            room.removeObject(self);
        }
    }
}