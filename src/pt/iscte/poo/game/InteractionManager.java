package pt.iscte.poo.game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import objects.Acid;
import objects.Baba;
import objects.Flag;
import objects.Ghost;
import objects.Hole;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

/**
 * Avalia as interacoes entre entidades apos cada movimento (morte e condicoes de vitoria).
 */
public class InteractionManager {

    /**
     * Possiveis resultados da verificacao de interacoes num turno.
     */
    public enum Result {
        NONE,
        PLAYER_DIED,
        LEVEL_WON
    }

    /**
     * Verifica todas as interacoes ativas na sala e retorna o desfecho do turno.
     *
     * @param room Sala atual
     * @param ruleManager Gestor de regras ativas
     * @return Resultado da interacao (NONE, PLAYER_DIED ou LEVEL_WON)
     */
    public Result checkInteractions(Room room, RuleManager ruleManager) {
        if (room == null || room.getPlayer() == null) {
            return Result.NONE;
        }

        Baba player = room.getPlayer();
        Point2D playerPos = player.getPosition();

        // 1. Verifica interacoes dos fantasmas (buracos e bandeira)
        Iterator<ImageTile> it = room.getObjects().iterator();
        while (it.hasNext()) {
            ImageTile tile = it.next();
            if (tile instanceof Ghost) {
                Point2D ghostPos = tile.getPosition();
                for (ImageTile other : getTilesAt(room, ghostPos)) {
                    if (other instanceof Flag) {
                        return Result.PLAYER_DIED;
                    }
                    if (other instanceof Hole && !((Hole) other).isCovered()) {
                        it.remove();
                        break;
                    }
                }
            }
        }

        List<ImageTile> tilesAtPlayer = getTilesAt(room, playerPos);

        // 2. Verifica se a Baba morreu (Ghost, Acid ou Hole)
        for (ImageTile tile : tilesAtPlayer) {
            if (tile instanceof Ghost || tile instanceof Acid) {
                return Result.PLAYER_DIED;
            }
            if (tile instanceof Hole && !((Hole) tile).isCovered()) {
                return Result.PLAYER_DIED;
            }
        }

        // 3. Verifica condicoes de vitoria via RuleManager (Flag ou BOX IS WIN)
        if (ruleManager.isWinningPosition(room, playerPos)) {
            return Result.LEVEL_WON;
        }

        return Result.NONE;
    }

    /**
     * Retorna todos os objetos presentes numa determinada posicao da sala.
     */
    private List<ImageTile> getTilesAt(Room room, Point2D pos) {
        List<ImageTile> result = new ArrayList<>();
        for (ImageTile tile : room.getObjects()) {
            if (tile.getPosition().equals(pos)) {
                result.add(tile);
            }
        }
        return result;
    }
}