/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.ui;

import javafx.application.Platform;
import pt.ipbeja.po2.snowman.model.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    private final BoardModel boardModel;
    private final Game game;
    private final GameView view;
    private List<String> moveHistory = new ArrayList<>();

    /**
     * Constructs the GameController with the specified board model, game logic and view.
     *
     * @param boardModel the BoardModel representing the game state
     * @param game the Game object controlling game logic and levels
     * @param view the GameView responsible for UI rendering and interaction
     */
    public GameController(BoardModel boardModel, Game game, GameView view) {
        this.boardModel = boardModel;
        this.game = game;
        this.view = view;
        this.view.setController(this);
    }

    /**
     * Moves the monster in the specified direction and records the move.
     * Checks if the snowman is completed after the move.
     *
     * @param direction the Direction in which to move the monster
     */
    public void moveMonster(Direction direction) {
        boardModel.moveMonster(direction);
        Position pos = boardModel.getState().getMonster().getPosition();
        moveHistory.add("Move " + boardModel.getState().getMoveCount() + ": " + direction +
                " (" + pos.getRow() + "," + pos.getCol() + ")");
        checkSnowmanCompletion();
    }

    /**
     * Checks whether the snowman has been completed and triggers the completion handler if true.
     */
    private void checkSnowmanCompletion() {
        if (boardModel.isSnowmanComplete()) {
            Platform.runLater(this::handleSnowmanCompletion);
        }
    }

    /**
     * Handles the actions to be performed when the snowman is completed.
     * Records the completion and asks the player if they want to advance to the next level.
     */
    public void handleSnowmanCompletion() {
        try {
            GameRecorder.recordCompletion(boardModel.getState(), moveHistory);

            boolean advance = view.showSnowmanCompletionDialog();
            if (advance) {
                advanceLevel();
            }
        } catch (IOException e) {
            view.showErrorDialog("Error\n", "Failed to save report");
        }
    }

    /**
     * Opens a save dialog and attempts to save the current game state to the selected file.
     */
    public void handleSaveAction() {
        File file = view.showSaveDialog();
        if (file == null) {
            System.out.println("Save canceled by user");
            return;
        }

        try {
            GameState state = boardModel.getState();
            GameSaver.save(state, file);
            view.showInfoDialog("Success", "Game saved successfully!");
            System.out.println("Game saved in: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("ERROR WHEN SAVING: " + e.getMessage());
            e.printStackTrace();
            view.showErrorDialog("Error", "Unable to save game");
        } catch (NullPointerException e) {
            System.out.println("ERROR: Invalid game state");
            view.showErrorDialog("Error", "Game data corrupted");
        }
    }

    /**
     * Advances to the next level if available, otherwise shows game completion dialog.
     */
    private void advanceLevel() {
        if (game.advanceLevel()) {
            updateGameState();
        } else {
            view.showGameCompletedDialog();
        }
    }

    /**
     * Updates the board model and view to reflect the current game state.
     */
    private void updateGameState() {
        GameState newState = game.getGameState();
        boardModel.updateState(newState);
        view.update(newState);
    }

    /**
     * Loads a saved game state from a file and updates the model and view.
     *
     * @param file the File from which to load the saved game
     * @return true if the saved game was loaded successfully, false otherwise
     */
    public boolean loadSavedGame(File file) {
        try {
            GameState savedState = GameSaver.load(file);
            boardModel.updateState(savedState);
            view.update(savedState);
            return true;
        } catch (Exception e) {
            showError("Error Loading", "Unable to load saved game");
            view.showErrorDialog("Error", "Corrupt or invalid file");
            return false;
        }
    }

    /**
     * Loads a custom level from the specified file path.
     *
     * @param filePath the String path to the custom level file
     * @return true if the custom level was loaded successfully, false otherwise
     */
    public boolean loadCustomLevel(String filePath) {
        try {
            boolean success = game.loadCustomLevel(filePath);
            if (success) {
                updateGameState();
            }
            return success;
        } catch (Exception e) {
            showError("Error Loading", "Invalid custom level");
            return false;
        }
    }

    /**
     * Loads a specific level by its index.
     *
     * @param levelIndex the index of the level to load
     * @return true if the level was loaded successfully, false otherwise
     */
    public boolean loadLevel(int levelIndex) {
        if (isValidLevelIndex(levelIndex)) {
            game.startLevel(levelIndex);
            updateGameState();
            return true;
        }
        return false;
    }

    /**
     * Checks if a given level index is valid.
     *
     * @param levelIndex the index to check
     * @return true if the index is within bounds, false otherwise
     */
    private boolean isValidLevelIndex(int levelIndex) {
        return levelIndex >= 0 && levelIndex < game.getLevelCount();
    }

    /**
     * Displays an error message dialog in the UI thread.
     *
     * @param title the title of the error dialog
     * @param message the error message content
     */
    private void showError(String title, String message) {
        Platform.runLater(() -> view.showErrorDialog(title, message));
    }

    /**
     * Resets the current level to its initial state.
     */
    public void resetLevel(){
        boardModel.resetLevel();
    }

    /**
     * Undoes the last move performed by the player, updating the model and view.
     */
    public void undoLastMove() {
        if (boardModel.undoLastMove()) {
            if (!moveHistory.isEmpty()){
                moveHistory.remove(moveHistory.size() -1);
            }
            view.update(boardModel.getState());
        }
    }

    /**
     * Redoes the last undone move, updating the model and view.
     */
    public void redoLastMove() {
        if (boardModel.redoLastMove()) {
            view.update(boardModel.getState());
        }
    }

    /**
     * Returns the current game state.
     *
     * @return the current GameState object
     */
    public GameState getState() {
        return boardModel.getState();
    }
}
