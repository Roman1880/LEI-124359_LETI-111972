package objects;

import pt.iscte.poo.game.GameEngine;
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
     * Move o fantasma na direcao oposta a do jogador e atualiza a sua imagem.
     *
     * @param playerDirection Direcao do movimento do jogador
     */
    public void move(Direction playerDirection) {
        Direction oppositeDir = playerDirection.opposite();
        setName("ghost-" + oppositeDir.name().toLowerCase().charAt(0));

        Point2D newPos = getPosition().plus(oppositeDir.asVector());
        if (GameEngine.getInstance().canGhostMoveTo(newPos, oppositeDir)) {
            setPosition(newPos);
        }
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