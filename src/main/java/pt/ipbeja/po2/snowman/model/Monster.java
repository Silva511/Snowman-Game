/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

/**
 * Representa o monstro no jogo.
 * O monstro é um elemento móvel que pode se mover em uma direção.
 */
public class Monster extends MobileElement {

    /**
     * Construtor que define a posição inicial do monstro.
     *
     * @param position posição inicial do monstro
     */
    public Monster(Position position) {
        super(position);
    }

    /**
     * Move o monstro na direção especificada.
     *
     * @param direction direção para onde o monstro deve se mover
     */
    public void move(Direction direction) {
        Position newPosition = this.getPosition().move(direction);
        this.setPosition(newPosition);
    }
}
