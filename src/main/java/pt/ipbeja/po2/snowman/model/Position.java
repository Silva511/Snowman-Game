/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

public class Position {
    private static final long serialVersionUID = 1L;
    private final int row;
    private final int col;

    /**
     * Construtor da posição, define a linha e a coluna.
     *
     * @param row índice da linha
     * @param col índice da coluna
     */
    public Position(int row, int col){
        this.row = row;
        this.col = col;
    }

    /**
     * Retorna a linha da posição.
     *
     * @return índice da linha
     */
    public int getRow() {
        return row;
    }

    /**
     * Retorna a coluna da posição.
     *
     * @return índice da coluna
     */
    public int getCol(){
        return col;
    }

    /**
     * Retorna uma nova posição resultante do movimento a partir da posição atual
     * na direção especificada.
     *
     * @param direction direção do movimento (UP, DOWN, LEFT, RIGHT)
     * @return nova posição após o movimento
     */
    public Position move(Direction direction){
        if(direction == Direction.UP){
            return new Position(row - 1, col);
        } else if (direction == Direction.DOWN) {
            return new Position(row + 1, col);
        } else if (direction == Direction.LEFT) {
            return new Position(row, col - 1);
        } else if (direction == Direction.RIGHT) {
            return new Position(row, col + 1);
        } else {
            return this;
        }
    }

    @Override
    public boolean equals(Object o) {
        Position position = (Position) o;
        return row == position.row && col == position.col;
    }
}
