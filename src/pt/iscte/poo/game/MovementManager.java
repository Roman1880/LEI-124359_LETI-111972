package pt.iscte.poo.game;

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
import objects.Rock;
import objects.Wall;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Gere a validacao de movimentos, limites da grelha e mecanicas de empurrar objetos.
 */
public class MovementManager {

    /**
     * Verifica se o jogador se pode mover para a posicao indicada na direcao dada,
     * tratando o empurrao de objetos Pushable.
     *
     * @param room Sala atual
     * @param ruleManager Gestor de regras ativas
     * @param position Posicao de destino
     * @param d Direcao do movimento
     * @return true se o movimento for possivel, false caso contrario
     */
    public boolean canMoveTo(Room room, RuleManager ruleManager, Point2D position, Direction d) {
        if (!isWithinBounds(room, position)) {
            return false;
        }

        List<ImageTile> tilesAtPos = getTilesAt(room, position);

        for (ImageTile tile : tilesAtPos) {
            if (tile instanceof Pushable) {
                Pushable pushable = (Pushable) tile;
                if (pushable.canBePushed() && pushable.canBePushedDirectly()) {
                    Point2D nextPos = position.plus(d.asVector());
                    if (!canPushInto(room, ruleManager, nextPos, pushable, d)) {
                        return false;
                    }

                    if (pushable instanceof Bomb) {
                        ((Bomb) pushable).ignite();
                    }
                    pushable.push(d);
                    handlePushedObjectLanding(room, (GameObject) pushable);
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

    /**
     * Move todos os fantasmas na direcao oposta a do jogador.
     *
     * @param room Sala atual
     * @param playerDirection Direcao em que o jogador se moveu
     */
    public void moveGhosts(Room room, RuleManager ruleManager, Direction playerDirection) {
        List<Ghost> ghosts = new ArrayList<>();
        for (ImageTile tile : room.getObjects()) {
            if (tile instanceof Ghost) {
                ghosts.add((Ghost) tile);
            }
        }
        for (Ghost ghost : ghosts) {
            ghost.move(room, ruleManager, this, playerDirection);
        }
    }


    /**
     * Verifica se o fantasma pode mover-se para a posicao indicada,
     * atravessando paredes, entrando na celula da Baba e empurrando objetos em seguranca.
     *
     * @param room Sala atual
     * @param ruleManager Gestor de regras ativas
     * @param position Posicao de destino do fantasma
     * @param ghostDir Direcao do movimento do fantasma
     * @return true se o fantasma puder mover-se, false caso contrario
     */
    public boolean canGhostMoveTo(Room room, RuleManager ruleManager, Point2D position, Direction ghostDir) {
        if (!isWithinBounds(room, position)) {
            return false;
        }

        List<ImageTile> tilesAtPos = getTilesAt(room, position);

        for (ImageTile tile : tilesAtPos) {
            if (tile instanceof Pushable) {
                Pushable pushable = (Pushable) tile;
                if (pushable.canBePushed()) {
                    Point2D nextPos = position.plus(ghostDir.asVector());
                    if (!canPushInto(room, ruleManager, nextPos, pushable, ghostDir)) {
                        return false;
                    }
                    pushable.push(ghostDir);
                    handlePushedObjectLanding(room, (GameObject) pushable);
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
     * Verifica se um objeto empurrado pode entrar na celula de destino,
     * permitindo empurrar Acid indiretamente e derreter Rock com Acid (e vice-versa).
     */
    public boolean canPushInto(Room room, RuleManager ruleManager, Point2D targetPos, Pushable pushedObj, Direction d) {
        if (!isWithinBounds(room, targetPos)) {
            return false;
        }

        List<ImageTile> tilesAtTarget = getTilesAt(room, targetPos);

        for (ImageTile tile : tilesAtTarget) {
            if ((pushedObj instanceof Rock && tile instanceof Acid)
                    || (pushedObj instanceof Acid && tile instanceof Rock)) {
                return true;
            }
            if (tile instanceof Acid) {
                Point2D beyondAcid = targetPos.plus(d.asVector());
                if (canPushInto(room, ruleManager, beyondAcid, (Pushable) tile, d)) {
                    ((Pushable) tile).push(d);
                    handlePushedObjectLanding(room, (GameObject) tile);
                    return true;
                }
                return false;
            }
            if (ruleManager.isStopPosition(room, targetPos)) {
                return false;
            }
            if (tile instanceof GameObject && !((GameObject) tile).isTransposable()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Trata os efeitos imediatos quando um objeto empurrado aterra numa celula.
     */
    public void handlePushedObjectLanding(Room room, GameObject obj) {
        Point2D pos = obj.getPosition();
        List<ImageTile> tiles = getTilesAt(room, pos);

        if (obj instanceof Rock) {
            for (ImageTile tile : tiles) {
                if (tile instanceof Acid) {
                    room.getObjects().remove(tile);
                    room.getObjects().remove(obj);
                    return;
                }
            }
        }

        if (obj instanceof Acid) {
            for (ImageTile tile : tiles) {
                if (tile instanceof Rock) {
                    room.getObjects().remove(tile);
                    room.getObjects().remove(obj);
                    return;
                }
            }
        }

        for (ImageTile tile : tiles) {
            if (tile instanceof Hole) {
                Hole hole = (Hole) tile;
                if (!hole.isCovered()) {
                    if (obj instanceof Box) {
                        hole.cover();
                        ((Box) obj).setInHole(true);
                    } else {
                        room.getObjects().remove(obj);
                    }
                    return;
                }
            }
        }
    }

    /**
     * Verifica se a coordenada esta dentro dos limites dinamicos da sala atual.
     */
    public boolean isWithinBounds(Room room, Point2D pos) {
        if (pos.getX() < 0 || pos.getY() < 0 || room == null) {
            return false;
        }
        int maxX = 0;
        int maxY = 0;
        for (ImageTile tile : room.getObjects()) {
            if (tile.getPosition().getX() > maxX) {
                maxX = tile.getPosition().getX();
            }
            if (tile.getPosition().getY() > maxY) {
                maxY = tile.getPosition().getY();
            }
        }
        return pos.getX() <= maxX && pos.getY() <= maxY;
    }

    /**
     * Retorna todos os objetos presentes numa determinada posicao da sala.
     */
    public List<ImageTile> getTilesAt(Room room, Point2D pos) {
        List<ImageTile> result = new ArrayList<>();
        for (ImageTile tile : room.getObjects()) {
            if (tile.getPosition().equals(pos)) {
                result.add(tile);
            }
        }
        return result;
    }
}