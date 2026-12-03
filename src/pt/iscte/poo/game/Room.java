package pt.iscte.poo.game;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import objects.Baba;
import objects.GameObject;
import objects.Ghost;
import objects.Hole;
import objects.Pushable;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/**
 * Representa uma sala ou nivel do jogo, contendo todos os objetos
 * e o jogador principal (Baba).
 */
public class Room {

    private List<ImageTile> objects;
    private String roomName;
    private Baba player;

    /**
     * Construtor da sala que inicializa a lista de objetos.
     */
    public Room() {
        objects = new ArrayList<>();
    }

    private void setName(String name) {
        roomName = name;
    }

    /**
     * Devolve o nome do ficheiro da sala.
     *
     * @return Nome da sala
     */
    public String getName() {
        return roomName;
    }

    /**
     * Adiciona um objeto grafico a sala.
     *
     * @param obj Objeto a adicionar
     */
    public void addObject(ImageTile obj) {
        objects.add(obj);
    }

    /**
     * Remove um objeto grafico da sala.
     *
     * @param obj Objeto a remover
     */
    public void removeObject(ImageTile obj) {
        objects.remove(obj);
    }

    /**
     * Devolve a lista de todos os objetos presentes na sala.
     *
     * @return Lista de ImageTile da sala
     */
    public List<ImageTile> getObjects() {
        return objects;
    }

    /**
     * Verifica se a coordenada esta dentro dos limites dinamicos desta sala.
     *
     * @param pos Posicao a verificar
     * @return true se estiver dentro dos limites, false caso contrario
     */
    public boolean isWithinBounds(Point2D pos) {
        if (pos.getX() < 0 || pos.getY() < 0) {
            return false;
        }
        int maxX = 0;
        int maxY = 0;
        for (ImageTile tile : objects) {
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
     *
     * @param pos Posicao na grelha
     * @return Lista de ImageTile nessa celula
     */
    public List<ImageTile> getTilesAt(Point2D pos) {
        List<ImageTile> result = new ArrayList<>();
        for (ImageTile tile : objects) {
            if (tile.getPosition().equals(pos)) {
                result.add(tile);
            }
        }
        return result;
    }

    /**
     * Move todos os fantasmas da sala na direcao oposta a do jogador.
     *
     * @param ruleManager Gestor de regras ativas
     * @param playerDirection Direcao do movimento do jogador
     */
    public void moveGhosts(RuleManager ruleManager, Direction playerDirection) {
        List<Ghost> ghosts = new ArrayList<>();
        for (ImageTile tile : objects) {
            if (tile instanceof Ghost) {
                ghosts.add((Ghost) tile);
            }
        }
        for (Ghost ghost : ghosts) {
            ghost.move(this, ruleManager, playerDirection);
        }
    }

    /**
     * Procura um objeto que implemente Pushable e possa ser empurrado
     * numa determinada posicao.
     *
     * @param pos Posicao a verificar
     * @return Objeto Pushable encontrado ou null se nao existir
     */
    public Pushable findPushableAt(Point2D pos) {
        for (ImageTile tile : objects) {
            if (tile instanceof GameObject && tile instanceof Pushable) {
                GameObject obj = (GameObject) tile;
                Pushable pushable = (Pushable) tile;
                if (obj.getPosition().equals(pos) && pushable.canBePushed()) {
                    return pushable;
                }
            }
        }
        return null;
    }

    /**
     * Indica se existe algum objeto Pushable ativo na posicao especificada.
     *
     * @param pos Posicao a verificar
     * @return true se existir um Pushable, false caso contrario
     */
    public boolean hasPushableAt(Point2D pos) {
        return findPushableAt(pos) != null;
    }

    /**
     * Procura um buraco aberto (ainda nao tapado) na posicao indicada.
     *
     * @param pos Posicao a verificar
     * @return Instancia de Hole aberta ou null se nao existir
     */
    public Hole findOpenHoleAt(Point2D pos) {
        for (ImageTile tile : objects) {
            if (tile instanceof Hole) {
                Hole hole = (Hole) tile;
                if (hole.getPosition().equals(pos) && !hole.isCovered()) {
                    return hole;
                }
            }
        }
        return null;
    }

    /**
     * Verifica se todos os objetos presentes na posicao indicada sao transponiveis.
     *
     * @param pos Posicao a verificar
     * @return true se nenhum objeto bloquear a passagem, false caso contrario
     */
    public boolean areObjectsTransposableAt(Point2D pos) {
        for (ImageTile tile : objects) {
            if (tile instanceof GameObject) {
                GameObject obj = (GameObject) tile;
                if (obj.getPosition().equals(pos) && !obj.isTransposable()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Le um ficheiro de nivel e cria a respetiva instancia de Room.
     *
     * @param f Ficheiro de texto com a configuracao da sala
     * @return Nova sala preenchida com os objetos lidos
     */
    public static Room readRoom(File f) {
        Room r = new Room();
        r.setName(f.getName());

        List<ImageTile> tiles = RoomLoader.loadRoom(f.getName());

        for (ImageTile tile : tiles) {
            r.addObject(tile);
            if (tile instanceof Baba) {
                r.player = (Baba) tile;
            }
        }

        return r;
    }

    /**
     * Devolve o jogador (Baba) presente nesta sala.
     *
     * @return Instancia de Baba
     */
    public Baba getPlayer() {
        return player;
    }
}