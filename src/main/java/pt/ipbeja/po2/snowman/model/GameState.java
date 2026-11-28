/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import java.util.List;

public class GameState {
    private List<List<PositionContent>> board;
    private Monster monster;
    private List<Snowball> snowballs;
    private boolean isCompleted;
    private int levelIndex;
    private int moveCount;

    /**
     * Constructs a GameState object.
     * Initializes all necessary data to represent the current game state.
     *
     * @param board the matrix representing the game board
     * @param monster the monster instance
     * @param snowballs the list of snowballs
     * @param levelIndex the current level index
     * @param moveCount the number of moves made so far
     */
    public GameState(List<List<PositionContent>> board, Monster monster, List<Snowball> snowballs, int levelIndex, int moveCount){
        this.board = board;
        this.monster = monster;
        this.snowballs = snowballs;
        this.isCompleted = false;
        this.levelIndex = levelIndex;
        this.moveCount = moveCount;
    }

    /**
     * Returns the game board as a matrix of PositionContent.
     *
     * @return the current game board
     */
    public List<List<PositionContent>> getBoard() {
        return board;
    }

    /**
     * Returns the current monster instance.
     *
     * @return the monster
     */
    public Monster getMonster() {
        return monster;
    }

    /**
     * Returns the list of snowballs currently in the game.
     *
     * @return the list of snowballs
     */
    public List<Snowball> getSnowballs() {
        return snowballs;
    }

    /**
     * Returns the index of the current level.
     *
     * @return the current level index
     */
    public int getLevelIndex() {
        return levelIndex;
    }

    /**
     * Returns the number of moves made so far in the current game.
     *
     * @return the move count
     */
    public int getMoveCount() {
        return moveCount;
    }

}
