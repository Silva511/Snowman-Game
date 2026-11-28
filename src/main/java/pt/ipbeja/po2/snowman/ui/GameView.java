/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.ui;

import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import pt.ipbeja.po2.snowman.model.*;

import java.io.File;
import java.util.Optional;

public class GameView extends GridPane implements View {
    private static final int CELL_SIZE = 60;

    // Images for board squares
    private Image noSnowImage;
    private Image snowImage;
    private Image blockImage;

    // Images for snowballs
    private Image smallBallImage;
    private Image averageBallImage;
    private Image bigBallImage;
    private Image largeAverageBallImage;
    private Image largeSmallBallImage;
    private Image averageSmallBallImage;
    private Image snowmanImage;

    // Image for monster
    private Image monsterImage;

    private BoardModel boardModel;
    private GameController controller;
    private File lastSavedFile;

    /**
     * Constructs a GameView with the specified BoardModel.
     *
     * @param boardModel the model representing the game board state
     */
    public GameView(BoardModel boardModel) {
        this.boardModel = boardModel;
        loadAllImages();
        initializeGrid();
    }

    /**
     * Loads all images used in the game view.
     */
    private void loadAllImages() {
        // Load board images
        noSnowImage = new Image("/no_snow.png");
        snowImage = new Image("/Snow.png");
        blockImage = new Image("/wall.png");

        // Load snowball images
        smallBallImage = new Image("/small.png");
        averageBallImage = new Image("/averageBall.png");
        bigBallImage = new Image("/bigBall.png");
        largeAverageBallImage = new Image("/bigAverageBall.png");
        largeSmallBallImage = new Image("/bigSmallBall.png");
        averageSmallBallImage = new Image("/bigSmallBall.png");
        snowmanImage = new Image("/Snowman.png");

        // Load monster image
        monsterImage = new Image("/monster.png");
    }

    /**
     * Initializes the grid layout of the game board.
     */
    private void initializeGrid() {
        this.setHgap(1);
        this.setVgap(1);
        this.setGridLinesVisible(true);
    }

    /**
     * Updates the game view with the current state.
     * Clears previous content and redraws the board, snowballs, and monster.
     *
     * @param state the current state of the game
     */
    @Override
    public void update(GameState state) {
        Platform.runLater(() -> {
            this.getChildren().clear();

            // Draw the board cells
            for (int row = 0; row < state.getBoard().size(); row++) {
                for (int col = 0; col < state.getBoard().get(row).size(); col++) {
                    PositionContent content = state.getBoard().get(row).get(col);
                    StackPane cell = createCell(content);
                    this.add(cell, col, row);
                }
            }

            // Draw snowballs
            for (Snowball snowball : state.getSnowballs()) {
                Position pos = snowball.getPosition();
                StackPane snowballPane = createSnowball(snowball);
                this.add(snowballPane, pos.getCol(), pos.getRow());
            }

            // Draw the monster
            Monster monster = state.getMonster();
            StackPane monsterPane = createMonster(monster);
            this.add(monsterPane, monster.getPosition().getCol(), monster.getPosition().getRow());
        });
    }

    /**
     * Creates a StackPane representing a board cell with the appropriate image.
     *
     * @param content the type of content in the board cell
     * @return a StackPane containing the image of the cell
     */
    private StackPane createCell(PositionContent content) {
        StackPane pane = new StackPane();
        pane.setPrefSize(CELL_SIZE, CELL_SIZE);

        ImageView imageView = new ImageView(getCellImage(content));
        imageView.setFitWidth(CELL_SIZE);
        imageView.setFitHeight(CELL_SIZE);

        pane.getChildren().add(imageView);
        return pane;
    }

    /**
     * Returns the image corresponding to the specified cell content.
     *
     * @param content the content type of the board cell
     * @return the image associated with the content type
     */
    private Image getCellImage(PositionContent content) {
        if (content == PositionContent.NO_SNOW) {
            return noSnowImage;
        } else if (content == PositionContent.SNOW) {
            return snowImage;
        } else if (content == PositionContent.BLOCK) {
            return blockImage;
        } else if (content == PositionContent.SNOWMAN) {
            return snowmanImage;
        } else {
            return noSnowImage;
        }
    }

    /**
     * Creates a StackPane representing a snowball with the correct image.
     *
     * @param snowball the snowball to display
     * @return a StackPane containing the snowball image
     */
    private StackPane createSnowball(Snowball snowball) {
        StackPane pane = new StackPane();
        pane.setPrefSize(CELL_SIZE, CELL_SIZE);

        ImageView imageView = new ImageView(getSnowballImage(snowball.getType()));
        imageView.setFitWidth(CELL_SIZE);
        imageView.setFitHeight(CELL_SIZE);

        pane.getChildren().add(imageView);
        return pane;
    }

    /**
     * Returns the image associated with a given snowball type.
     *
     * @param type the type of snowball
     * @return the image corresponding to the snowball type
     */
    private Image getSnowballImage(SnowballType type) {
        if (type == SnowballType.SMALL) {
            return smallBallImage;
        } else if (type == SnowballType.AVERAGE) {
            return averageBallImage;
        } else if (type == SnowballType.BIG) {
            return bigBallImage;
        } else if (type == SnowballType.BIG_AVERAGE) {
            return largeAverageBallImage;
        } else if (type == SnowballType.BIG_SMALL) {
            return largeSmallBallImage;
        } else if (type == SnowballType.AVERAGE_SMALL) {
            return averageSmallBallImage;
        } else if (type == SnowballType.BIG_AVERAGE_SMALL) {
            return snowmanImage;
        } else {
            return smallBallImage;
        }
    }

    /**
     * Creates a StackPane representing the monster with its image.
     *
     * @param monster the monster to display
     * @return a StackPane containing the monster image
     */
    private StackPane createMonster(Monster monster) {
        StackPane pane = new StackPane();
        pane.setPrefSize(CELL_SIZE, CELL_SIZE);

        ImageView imageView = new ImageView(monsterImage);
        imageView.setFitWidth(CELL_SIZE);
        imageView.setFitHeight(CELL_SIZE);

        pane.getChildren().add(imageView);
        return pane;
    }

    /**
     * Shows a confirmation dialog when a snowman is completed.
     *
     * @return true if the player chooses to proceed to the next level, false otherwise
     */
    @Override
    public boolean showSnowmanCompletionDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Complete Snowman");
        alert.setHeaderText("Congratulations! You have completed the snowman.");
        alert.setContentText("A report was generated in the 'reports' folder.\nWant to take it to the next level?");

        ButtonType nextLevelButton = new ButtonType("Next Level", ButtonBar.ButtonData.OK_DONE);
        ButtonType stayButton = new ButtonType("Continue", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(nextLevelButton, stayButton);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == nextLevelButton;
    }

    /**
     * Shows an informational dialog when the entire game is completed.
     */
    @Override
    public void showGameCompletedDialog() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Game Completed!");
            alert.setHeaderText("Congratulations!");
            alert.setContentText("You have completed all levels of the game!");
            alert.showAndWait();
        });
    }

    /**
     * Shows an error dialog with the specified title and message.
     *
     * @param title   the title of the error dialog
     * @param message the message describing the error
     */
    @Override
    public void showErrorDialog(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Shows an informational dialog with the specified title and message.
     *
     * @param title   the title of the information dialog
     * @param message the informational message
     */
    @Override
    public void showInfoDialog(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Notifies the controller that the snowman has been completed.
     */
    @Override
    public void notifySnowmanCompletion() {
        if (controller != null) {
            controller.handleSnowmanCompletion();
        }
    }

    /**
     * Opens a file save dialog to save the current game state.
     *
     * @return the selected file to save the game, or null if no file was selected or an error occurred
     */
    public File showSaveDialog() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Game");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Game Files", "*.snow")
            );
            lastSavedFile = fileChooser.showSaveDialog(this.getScene().getWindow());
            return lastSavedFile;
        } catch (NullPointerException e) {
            System.err.println("Error: Game window is not available");
            return null;
        }
    }

    /**
     * Sets the controller for this view.
     *
     * @param controller the game controller to be associated with this view
     */
    public void setController(GameController controller) {
        this.controller = controller;
    }
}
