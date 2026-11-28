/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import pt.ipbeja.po2.snowman.model.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;

public class Main extends Application {

    private BoardModel model;
    private GameController controller;
    private GameView view;
    private Game game;
    private Stage primaryStage;
    private ListView<String> moveHistoryList;
    private AudioManager audioManager;


    /**
     * Entry point for the JavaFX application.
     * Initializes the game, UI and audio management.
     *
     * @param primaryStage The main stage/window of the application.
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        initializeGame();
        setupUI();

        // Initialize and play background music
        this.audioManager = new AudioManager();
        audioManager.playBackgroundMusic();

        // Pause music when window loses focus, resume when gains focus
        primaryStage.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                audioManager.resumeBackgroundMusic();
            } else {
                audioManager.pauseBackgroundMusic();
            }
        });

        primaryStage.setOnCloseRequest(e -> {
            audioManager.stopBackgroundMusic();
        });
    }

    /**
     * Initializes the game model, view and controller.
     */
    private void initializeGame() {
        this.game = new Game();
        game.startGame(); // Starts the game

        GameState initialState = game.getGameState(); // Gets initial game state

        this.model = new BoardModel(
                initialState.getBoard(),
                initialState.getMonster(),
                initialState.getSnowballs(),
                initialState.getLevelIndex());

        this.view = new GameView(model);

        this.controller = new GameController(model, game, view);

        model.setView(view);
    }

    /**
     * Sets up the user interface including the menu, game view, and move history panel.
     */
    private void setupUI() {
        // Setup menu bar
        MenuBar menuBar = createMenuBar();

        // Move history list and label
        moveHistoryList = new ListView<>();
        moveHistoryList.setPrefHeight(100);
        Label historyLabel = new Label("Histórico de Movimentos:");

        // Vertical box containing label and list
        VBox historyBox = new VBox(5, historyLabel, moveHistoryList);

        // Main layout container
        VBox root = new VBox(10, menuBar, view, historyBox);
        root.setStyle("-fx-padding: 10; -fx-background-color: #f0f0f0;");

        Scene scene = new Scene(root);

        setupKeyboardControls(scene);

        primaryStage.setWidth(645);
        primaryStage.setHeight(800);
        primaryStage.setResizable(false);

        primaryStage.setTitle("A Good Snowman Is Hard To Build");
        primaryStage.setScene(scene);
        primaryStage.show();
        view.update(controller.getState());
    }

    /**
     * Creates and returns the main menu bar with File, Game and Audio menus.
     *
     * @return The configured MenuBar instance.
     */
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        // File menu and items
        Menu fileMenu = new Menu("File");

        MenuItem loadLevelItem = new MenuItem("Load Level");
        MenuItem saveGameItem = new MenuItem("Save Game");

        loadLevelItem.setOnAction(e -> loadLevel());
        saveGameItem.setOnAction(e -> saveGame());

        fileMenu.getItems().addAll(loadLevelItem, saveGameItem, new SeparatorMenuItem());

        // Game menu and items
        Menu gameMenu = new Menu("Game");
        MenuItem restartItem = new MenuItem("Restart Game");
        MenuItem undoItem = new MenuItem("Undo");
        MenuItem redoItem = new MenuItem("Redo");
        MenuItem exitItem = new MenuItem("Exit");

        restartItem.setOnAction(e -> restartGame());
        exitItem.setOnAction(e -> primaryStage.close());
        undoItem.setOnAction(e -> undoLastMove());
        redoItem.setOnAction(e -> redoLastMove());

        // Keyboard shortcuts for undo (Ctrl+Z) and redo (Ctrl+Y)
        undoItem.setAccelerator(new KeyCodeCombination(KeyCode.Z, KeyCombination.CONTROL_DOWN));
        redoItem.setAccelerator(new KeyCodeCombination(KeyCode.Y, KeyCombination.CONTROL_DOWN));

        gameMenu.getItems().addAll(restartItem, new SeparatorMenuItem(), undoItem, redoItem, exitItem);

        // Audio menu and items
        Menu audioMenu = new Menu("Audio");

        MenuItem muteItem = new MenuItem("Mute/Unmute");
        muteItem.setOnAction(e -> audioManager.toggleMute());

        Slider volumeSlider = new Slider(0, 1, 0.5);
        volumeSlider.setShowTickLabels(true);
        volumeSlider.setShowTickMarks(true);
        volumeSlider.setMajorTickUnit(0.25);
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            audioManager.setVolume(newVal.doubleValue());
        });

        CustomMenuItem volumeItem = new CustomMenuItem(volumeSlider);
        volumeItem.setHideOnClick(false);

        audioMenu.getItems().addAll(muteItem, volumeItem);

        menuBar.getMenus().addAll(fileMenu, gameMenu, audioMenu);
        return menuBar;
    }

    /**
     * Opens a file chooser dialog to load a game or custom level file.
     * Loads the selected file into the game.
     */
    private void loadLevel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Game");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Saved Game Files", "*.snow")
        );

        File selectedFile = fileChooser.showOpenDialog(primaryStage);
        if (selectedFile != null) {
            boolean success;
            if (selectedFile.getName().endsWith(".snow")) {
                testSavedGame(selectedFile);
                success = controller.loadSavedGame(selectedFile);
            } else {
                success = controller.loadCustomLevel(selectedFile.getAbsolutePath());
            }

            if (success) {
                view.update(controller.getState());
            } else {
                showAlert("Error", "Unable to load game/level");
            }
        }
    }

    /**
     * Restarts the current level after user confirmation.
     */
    private void restartGame() {
        try {
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setTitle("Restart Game");
            confirmDialog.setHeaderText("Are you sure you want to restart?");
            confirmDialog.setContentText("All progress at the current level will be lost.");

            Optional<ButtonType> result = confirmDialog.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                controller.resetLevel();
                moveHistoryList.getItems().clear();
                // Forçar redraw ou requestFocus pode ser necessário aqui
                showAlert("Game Restarted", "The game has been restarted successfully.");
            }
        } catch (Exception e) {
            showAlert("Error", "Unable to restart game: " + e.getMessage());
        }
    }

    /**
     * Calls the controller to save the current game.
     */
    private void saveGame() {
        controller.handleSaveAction();
    }

    /**
     * Displays an information alert with given title and message.
     *
     * @param title The alert title.
     * @param message The alert message content.
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Sets up keyboard controls for moving the monster and other actions.
     * Updates the move history list accordingly.
     *
     * @param scene The JavaFX Scene to set key event handlers on.
     */
    private void setupKeyboardControls(Scene scene) {
        scene.setOnKeyPressed(e -> {
            // Ensure the scene root has focus
            scene.getRoot().requestFocus();

            Position before = controller.getState().getMonster().getPosition();

            KeyCode code = e.getCode();
            if (code == KeyCode.UP) {
                controller.moveMonster(Direction.UP);
            } else if (code == KeyCode.DOWN) {
                controller.moveMonster(Direction.DOWN);
            } else if (code == KeyCode.LEFT) {
                controller.moveMonster(Direction.LEFT);
            } else if (code == KeyCode.RIGHT) {
                controller.moveMonster(Direction.RIGHT);
            } else if (code == KeyCode.R) {
                controller.resetLevel();
            }

            Position after = controller.getState().getMonster().getPosition();

            if (!before.equals(after)) {
                // Add formatted move: (row,col) -> KeyCode
                String move = String.format("(%d,%d) -> %s",
                        before.getRow(), before.getCol(), e.getCode());
                moveHistoryList.getItems().add(move);
            }

            view.update(controller.getState());
        });
        // Request focus on root to enable keyboard input
        scene.getRoot().requestFocus();
    }

    /**
     * Undoes the last move made in the game and updates move history.
     */
    private void undoLastMove() {
        controller.undoLastMove();
        if (!moveHistoryList.getItems().isEmpty()) {
            moveHistoryList.getItems().remove(moveHistoryList.getItems().size() - 1);
        }
    }

    /**
     * Redoes the last undone move.
     */
    private void redoLastMove() {
        controller.redoLastMove();
    }

    /**
     * Utility method to print the content of a saved game file for debugging.
     *
     * @param file The saved game file to read.
     */
    private void testSavedGame(File file) {
        try {
            System.out.println("=== TESTING FILE ===");
            List<String> lines = Files.readAllLines(file.toPath());
            lines.forEach(System.out::println);
        } catch (IOException e) {
            showAlert("Error", "Failed to read file: " + e.getMessage());
        }
    }

    /**
     * Main method to launch the JavaFX application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
