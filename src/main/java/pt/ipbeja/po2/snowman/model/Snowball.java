/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

/**
 * Representa uma bola de neve no jogo, que pode ter um tipo e
 * pode estar empilhada sobre outra bola de neve.
 */
public class Snowball extends MobileElement {
    private SnowballType type;
    private Snowball stacked; // Referência para a bola de neve empilhada
    private boolean movable;  // Indica se a bola pode ser movida

    /**
     * Construtor que inicializa a bola de neve com a posição e o tipo.
     * Inicialmente, não possui bola empilhada e pode ser movida.
     *
     * @param position posição inicial da bola de neve
     * @param type tipo da bola de neve (SMALL, AVERAGE, BIG)
     */
    public Snowball(Position position, SnowballType type) {
        super(position);
        this.type = type;
        this.stacked = null;
        this.movable = true;
    }

    /**
     * Retorna o tipo da bola de neve.
     *
     * @return o tipo da bola de neve
     */
    public SnowballType getType() {
        return type;
    }

    /**
     * Cria uma cópia da bola de neve na mesma posição com o mesmo tipo.
     *
     * @return nova instância de Snowball idêntica a esta
     */
    public Snowball copy() {
        return new Snowball(new Position(this.getPosition().getRow(), this.getPosition().getCol()), type);
    }

    /**
     * Define a bola de neve que está empilhada sobre esta bola.
     * Se uma bola estiver empilhada, esta bola não pode ser movida.
     *
     * @param top bola de neve empilhada sobre esta bola (ou null para nenhuma)
     */
    public void setStacked(Snowball top) {
        this.stacked = top;
        this.movable = (top == null);
    }

    /**
     * Retorna a bola de neve empilhada sobre esta bola.
     *
     * @return bola empilhada sobre esta bola, ou null se não houver
     */
    public Snowball getStacked() {
        return stacked;
    }

    /**
     * Remove o empilhamento da bola de neve sobre esta bola,
     * tornando-a móvel novamente.
     */
    public void unstack() {
        if (this.stacked != null) {
            this.stacked.setStacked(null);
            this.stacked = null;
            this.movable = true;
        }
    }

    /**
     * Altera o tipo da bola de neve.
     *
     * @param snowballType novo tipo para a bola de neve
     */
    public void setType(SnowballType snowballType) {
        this.type = snowballType;
    }
}
