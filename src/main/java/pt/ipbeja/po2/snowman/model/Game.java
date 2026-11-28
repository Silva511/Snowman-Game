/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Game {

    private List<Level> levels;
    private GameState gameState;

    /**
     * Constructs a new Game instance.
     * Initializes the list of levels and loads the default levels.
     */
    public Game() {
        this.levels = new ArrayList<>();
        loadDefaultLevels();
    }

    /**
     * Loads a custom level from a file.
     * If loading is successful, adds the level to the list and initializes the game state.
     *
     * @param filePath the path to the level file
     * @return true if the level was loaded successfully, false otherwise
     */
    public boolean loadCustomLevel(String filePath) {
        try {
            Level level = LevelLoader.loadLevel(filePath);
            levels.add(level);
            gameState = new GameState(
                    level.getInitialBoard(),
                    level.getInitialMonster(),
                    level.getInitialSnowballs(),
                    levels.size() - 1,
                    0
            );
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Loads the default levels into the game.
     */
    private void loadDefaultLevels() {
        levels.add(LevelCreator.createLevel1());
        levels.add(LevelCreator.createLevel2());
    }

    /**
     * Advances the game to the next level if one exists.
     * Updates the game state accordingly.
     *
     * @return true if the level was advanced successfully, false if there are no more levels
     */
    public boolean advanceLevel() {
        int currentIndex = gameState.getLevelIndex();
        if (currentIndex + 1 < levels.size()) {
            Level nextLevel = levels.get(currentIndex + 1);
            gameState = new GameState(
                    nextLevel.getInitialBoard(),
                    nextLevel.getInitialMonster(),
                    nextLevel.getInitialSnowballs(),
                    currentIndex + 1,
                    0
            );
            return true;
        }
        return false; // No more levels available
    }

    /**
     * Starts the game from the specified level index.
     *
     * @param levelIndex the index of the level to start
     */
    public void startLevel(int levelIndex) {
        if (levelIndex >= 0 && levelIndex < levels.size()) {
            Level level = levels.get(levelIndex);
            gameState = new GameState(
                    level.getInitialBoard(),
                    level.getInitialMonster(),
                    level.getInitialSnowballs(),
                    levelIndex,
                    0
            );
        }
    }

    /**
     * Returns the total number of levels available in the game.
     *
     * @return the total count of levels
     */
    public int getLevelCount() {
        return levels.size();
    }

    /**
     * Starts the game from the first level.
     */
    public void startGame() {
        Level firstLevel = levels.get(0);
        gameState = new GameState(
                firstLevel.getInitialBoard(),
                firstLevel.getInitialMonster(),
                firstLevel.getInitialSnowballs(),
                0,
                0
        );
    }

    /**
     * Returns the current state of the game.
     *
     * @return the current GameState instance
     */
    public GameState getGameState() {
        return gameState;
    }
}
