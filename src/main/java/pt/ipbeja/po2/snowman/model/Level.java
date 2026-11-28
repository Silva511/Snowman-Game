/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import java.util.ArrayList;
import java.util.List;

public class Level {
    private final List<List<PositionContent>> initialBoard;  // Initial game board
    private final Monster initialMonster;                     // Initial monster
    private final List<Snowball> initialSnowballs;            // Initial snowballs
    private int levelIndex;                      // Level index or number

    /**
     * Constructs a Level object.
     * Initializes the initial state of the level including board, monster,
     * snowballs, goal position, and level index.
     *
     * @param board the initial game board matrix
     * @param monster the initial monster
     * @param snowballs the initial list of snowballs
     * @param levelIndex the level index
     */
    public Level(List<List<PositionContent>> board, Monster monster, List<Snowball> snowballs, int levelIndex) {
        this.initialBoard = copyBoard(board);
        this.initialMonster = new Monster(new Position(monster.getPosition().getRow(), monster.getPosition().getCol()));
        this.initialSnowballs = copySnowballs(snowballs);
        this.levelIndex = levelIndex;
    }

    /**
     * Creates a deep copy of the board (list of lists).
     *
     * @param original the original board
     * @return a deep copy of the board
     */
    private List<List<PositionContent>> copyBoard(List<List<PositionContent>> original) {
        List<List<PositionContent>> copy = new ArrayList<>();
        for (List<PositionContent> row : original){
            copy.add(new ArrayList<>(row));
        }
        return copy;
    }

    /**
     * Creates a deep copy of the list of snowballs,
     * preserving the stacking structure.
     *
     * @param original the original list of snowballs
     * @return a deep copy of the snowballs list with stacking restored
     */
    private List<Snowball> copySnowballs(List<Snowball> original) {
        List<Snowball> copy = new ArrayList<>();
        for(Snowball snowball : original){
            copy.add(snowball.copy());
        }

        // Rebuild stacking relations among copied snowballs
        for (int i = 0; i < original.size(); i++) {
            Snowball originalStacked = original.get(i).getStacked();
            if(originalStacked != null){
                int stackedIndex = original.indexOf(originalStacked);

                // Check if the stacked snowball still exists
                if(stackedIndex >= 0) {
                    copy.get(i).setStacked(copy.get(stackedIndex));
                }
            }
        }
        return copy;
    }

    /**
     * Returns the initial game board.
     *
     * @return the initial board matrix
     */
    public List<List<PositionContent>> getInitialBoard() {
        return initialBoard;
    }

    /**
     * Returns the initial monster.
     *
     * @return the initial monster
     */
    public Monster getInitialMonster() {
        return initialMonster;
    }

    /**
     * Returns the initial list of snowballs.
     *
     * @return the initial snowballs list
     */
    public List<Snowball> getInitialSnowballs() {
        return initialSnowballs;
    }
}
