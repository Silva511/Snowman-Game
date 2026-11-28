/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the game board model for the Snowman game.
 * Manages the game state including monster movement, snowball stacking,
 * and undo/redo functionality.
 */
public class BoardModel {
    private List<List<PositionContent>> board;
    private Monster monster;
    private View view;
    private List<Snowball> snowballs;

    private final Position initialMonsterPosition;
    private final List<List<PositionContent>> initialBoard;
    private final List<Snowball> initialSnowballs;
    private int levelIndex;
    private int moveCount;

    private List<GameState> stateHistory = new ArrayList<>();
    private int currentStateIndex = -1;
    private static final int MAX_HISTORY = 50;

    private int redoAvailable = 0;

    /**
     * Constructs a new BoardModel with initial game state.
     *
     * @param board the initial board configuration
     * @param monster the monster character
     * @param snowballs the initial snowballs on the board
     * @param levelIndex the current level index
     */
    public BoardModel(List<List<PositionContent>> board, Monster monster, List<Snowball> snowballs, int levelIndex) {
        this.board = copyBoard(board);
        this.monster = monster;
        this.snowballs = snowballs;
        this.levelIndex = levelIndex;
        this.moveCount = 0;

        this.initialMonsterPosition = monster.getPosition();
        this.initialBoard = copyBoard(board);
        this.initialSnowballs = copySnowballs(snowballs);
    }

    /**
     * Updates the model state from a saved GameState.
     *
     * @param state the GameState to restore
     */
    public void updateState(GameState state) {
        this.board = copyBoard(state.getBoard());
        this.monster = state.getMonster();
        this.snowballs = copySnowballs(state.getSnowballs());
        this.levelIndex = state.getLevelIndex();
        this.moveCount = state.getMoveCount();

        notifyView();
    }

    /**
     * Sets the view associated with this model.
     *
     * @param view the view to notify of changes
     */
    public void setView(View view){
        this.view = view;
    }

    /**
     * Gets the current game state.
     *
     * @return a new GameState representing the current model state
     */
    public GameState getState() {
        return new GameState(board, monster, snowballs, levelIndex, moveCount);
    }

    /**
     * Moves the monster in the specified direction if possible.
     * Handles snowball pushing and stacking logic.
     *
     * @param direction the direction to move the monster
     */
    public void moveMonster(Direction direction) {
        saveState();
        Position currentPosition = monster.getPosition();
        Position nextPosition = getNextPosition(currentPosition, direction);

        if (!isInBounds(nextPosition) || board.get(nextPosition.getRow()).get(nextPosition.getCol()) == PositionContent.BLOCK) {
            return; // Movement blocked by wall
        }

        Snowball snowballAtNextPos = getSnowballAt(nextPosition);

        if (snowballAtNextPos != null && snowballAtNextPos.getType() == SnowballType.BIG_AVERAGE_SMALL) {
            return; // Block movement by complete snowman
        }

        boolean movedSnowball = false;

        if (snowballAtNextPos != null) {
            SnowballType type = snowballAtNextPos.getType();

            if (type == SnowballType.AVERAGE_SMALL || type == SnowballType.BIG_SMALL || type == SnowballType.BIG_AVERAGE) {
                SnowballType top;
                SnowballType remaining;

                if (type == SnowballType.AVERAGE_SMALL) {
                    top = SnowballType.SMALL;
                    remaining = SnowballType.AVERAGE;
                } else if (type == SnowballType.BIG_SMALL) {
                    top = SnowballType.SMALL;
                    remaining = SnowballType.BIG;
                } else { // BIG_AVERAGE
                    top = SnowballType.AVERAGE;
                    remaining = SnowballType.BIG;
                }

                Position snowballNextPosition = getNextPosition(nextPosition, direction);
                if (!isInBounds(snowballNextPosition) || getSnowballAt(snowballNextPosition) != null ||
                        board.get(snowballNextPosition.getRow()).get(snowballNextPosition.getCol()) == PositionContent.BLOCK) {
                    return; // cannot push top
                }

                snowballAtNextPos.setType(remaining);
                Snowball newTop = new Snowball(snowballNextPosition, top);
                snowballs.add(newTop);

                notifyView();
                return;
            }

            Position snowballNextPosition = getNextPosition(nextPosition, direction);
            Snowball blockingSnowball = getSnowballAt(snowballNextPosition);

            if (blockingSnowball != null) {
                if (canStack(snowballAtNextPos, blockingSnowball)) {
                    stackSnowballs(snowballAtNextPos, blockingSnowball);
                    movedSnowball = true;
                } else {
                    return;
                }
            } else if (canMoveSnowball(snowballAtNextPos, direction)) {
                moveSnowball(snowballAtNextPos, direction);
                movedSnowball = true;
            } else {
                return;
            }
        }

        if (snowballAtNextPos == null || movedSnowball) {
            monster.setPosition(nextPosition);
        }

        incrementMoveCount();
        notifyView();

        if (isSnowmanComplete()) {
            notifySnowmanCompleted();
        }
    }

    /**
     * Notifies the view that a snowman has been completed.
     */
    private void notifySnowmanCompleted() {
        if (view != null) {
            Platform.runLater(() -> view.notifySnowmanCompletion());
        }
    }

    /**
     * Gets the snowball at a specific position.
     *
     * @param position the position to check
     * @return the Snowball at the position, or null if none exists
     */
    private Snowball getSnowballAt(Position position) {
        for (Snowball s : snowballs) {
            if (s.getPosition().equals(position)) {
                return s;
            }
        }
        return null;
    }

    /**
     * Increments the move counter.
     */
    private void incrementMoveCount() {
        this.moveCount++;
    }

    /**
     * Moves a snowball in the specified direction if possible.
     * Handles individual snowballs and stacked snowballs differently.
     *
     * @param snowball the snowball to move
     * @param direction the direction to move
     */
    private void moveSnowball(Snowball snowball, Direction direction) {
        if (snowball.getStacked() != null && snowball.getStacked().getStacked() == snowball) {
            return;
        }

        Position newPosition = getNextPosition(snowball.getPosition(), direction);

        if (isInBounds(newPosition) && board.get(newPosition.getRow()).get(newPosition.getCol()) != PositionContent.BLOCK) {
            Snowball topBall = snowball.getStacked();

            if (topBall != null) {
                if (canPushStacked(snowball, topBall, direction)) {
                    pushStackedSnowballs(snowball, topBall, direction);
                    return;
                }
            }

            boolean wasOnSnow = board.get(newPosition.getRow()).get(newPosition.getCol()) == PositionContent.SNOW;
            snowball.setPosition(newPosition);

            if (wasOnSnow) {
                growSnowball(snowball);
                board.get(newPosition.getRow()).set(newPosition.getCol(), PositionContent.NO_SNOW);
            }
        }
    }

    /**
     * Checks if a stacked snowball can be pushed in a direction.
     *
     * @param base the base snowball
     * @param top the top snowball
     * @param direction the direction to push
     * @return true if the stack can be pushed, false otherwise
     */
    private boolean canPushStacked(Snowball base, Snowball top, Direction direction) {
        boolean validStack = (base.getType() == SnowballType.BIG &&
                (top.getType() == SnowballType.AVERAGE || top.getType() == SnowballType.SMALL)) ||
                (base.getType() == SnowballType.AVERAGE && top.getType() == SnowballType.SMALL);

        if (!validStack) return false;

        Position newPosition = getNextPosition(top.getPosition(), direction);
        return isInBounds(newPosition) &&
                board.get(newPosition.getRow()).get(newPosition.getCol()) != PositionContent.BLOCK &&
                getSnowballAt(newPosition) == null;
    }

    /**
     * Pushes a stack of snowballs in a direction.
     *
     * @param base the base snowball
     * @param top the top snowball
     * @param direction the direction to push
     */
    private void pushStackedSnowballs(Snowball base, Snowball top, Direction direction) {
        Position newTopPosition = getNextPosition(top.getPosition(), direction);
        top.setPosition(newTopPosition);
        top.unstack();

        Position newBasePosition = getNextPosition(base.getPosition(), direction);
        base.setPosition(newBasePosition);

        boolean wasOnSnow = board.get(newBasePosition.getRow()).get(newBasePosition.getCol()) == PositionContent.SNOW;
        if (wasOnSnow) {
            board.get(newBasePosition.getRow()).set(newBasePosition.getCol(), PositionContent.NO_SNOW);
        }
    }

    /**
     * Checks if a snowball can move in a direction.
     *
     * @param snowball the snowball to check
     * @param direction the direction to move
     * @return true if the snowball can move, false otherwise
     */
    private boolean canMoveSnowball(Snowball snowball, Direction direction) {
        if (snowball.getType() == SnowballType.BIG_AVERAGE_SMALL) {
            return false;
        }

        if (snowball.getStacked() != null && snowball.getStacked().getStacked() == snowball) {
            return false;
        }

        if (snowball.getStacked() != null) {
            return canPushStacked(snowball, snowball.getStacked(), direction);
        }

        Position newPosition = getNextPosition(snowball.getPosition(), direction);
        return isInBounds(newPosition) &&
                board.get(newPosition.getRow()).get(newPosition.getCol()) != PositionContent.BLOCK;
    }

    /**
     * Grows a snowball to the next size if possible.
     *
     * @param snowball the snowball to grow
     */
    private void growSnowball(Snowball snowball) {
        if (snowball.getType() == SnowballType.SMALL) {
            snowball.setType(SnowballType.AVERAGE);
        } else if (snowball.getType() == SnowballType.AVERAGE) {
            snowball.setType(SnowballType.BIG);
        }
    }

    /**
     * Checks if a position is within board bounds.
     *
     * @param position the position to check
     * @return true if the position is valid, false otherwise
     */
    private boolean isInBounds(Position position) {
        return position.getRow() >= 0 && position.getRow() < board.size()
                && position.getCol() >= 0 && position.getCol() < board.get(0).size();
    }

    /**
     * Calculates the next position based on current position and direction.
     *
     * @param position the current position
     * @param direction the movement direction
     * @return the new position after movement
     */
    private Position getNextPosition(Position position, Direction direction) {
        if (direction == Direction.UP) {
            return new Position(position.getRow() - 1, position.getCol());
        } else if (direction == Direction.DOWN) {
            return new Position(position.getRow() + 1, position.getCol());
        } else if (direction == Direction.LEFT) {
            return new Position(position.getRow(), position.getCol() - 1);
        } else if (direction == Direction.RIGHT) {
            return new Position(position.getRow(), position.getCol() + 1);
        } else {
            return position;
        }
    }

    /**
     * Determines the resulting type when stacking two snowballs.
     *
     * @param top the top snowball type
     * @param bottom the bottom snowball type
     * @return the combined snowball type, or null if invalid combination
     */
    private SnowballType getStackedType(SnowballType top, SnowballType bottom) {
        if (bottom == SnowballType.BIG) {
            if (top == SnowballType.AVERAGE) return SnowballType.BIG_AVERAGE;
            if (top == SnowballType.SMALL) return SnowballType.BIG_SMALL;
        }
        if (bottom == SnowballType.BIG_AVERAGE && top == SnowballType.SMALL) {
            return SnowballType.BIG_AVERAGE_SMALL;
        }
        if (bottom == SnowballType.AVERAGE && top == SnowballType.SMALL) {
            return SnowballType.AVERAGE_SMALL;
        }
        if (bottom == SnowballType.BIG_SMALL && top == SnowballType.AVERAGE) {
            return SnowballType.BIG_AVERAGE_SMALL;
        }
        return null;
    }

    /**
     * Checks if two snowballs can be stacked.
     *
     * @param top the top snowball
     * @param bottom the bottom snowball
     * @return true if stacking is valid, false otherwise
     */
    private boolean canStack(Snowball top, Snowball bottom) {
        return getStackedType(top.getType(), bottom.getType()) != null;
    }

    /**
     * Stacks one snowball on top of another.
     *
     * @param top the snowball to place on top
     * @param bottom the snowball to serve as base
     */
    private void stackSnowballs(Snowball top, Snowball bottom) {
        SnowballType newType = getStackedType(top.getType(), bottom.getType());
        if (newType != null) {
            bottom.setType(newType);
            snowballs.remove(top);
            notifyView();
        }
    }

    /**
     * Resets the level to its initial state.
     */
    public void resetLevel() {
        this.board = copyBoard(this.initialBoard);
        this.monster = new Monster(this.initialMonsterPosition);
        this.snowballs = copySnowballs(this.initialSnowballs);
        this.moveCount = 0;

        notifyView();
    }

    /**
     * Notifies the view to update based on current state.
     */
    private void notifyView(){
        if (view != null){
            view.update(getState());
        }
    }

    /**
     * Creates a deep copy of the game board.
     *
     * @param boardOriginal the original board to copy
     * @return a new independent copy of the board
     */
    private List<List<PositionContent>> copyBoard(List<List<PositionContent>> boardOriginal){
        List<List<PositionContent>> copy = new ArrayList<>();
        for (List<PositionContent> row : boardOriginal){
            copy.add(new ArrayList<>(row));
        }
        return copy;
    }

    /**
     * Creates a deep copy of the snowballs list.
     *
     * @param snowballOriginal the original snowballs to copy
     * @return a new independent copy of the snowballs
     */
    private List<Snowball> copySnowballs(List<Snowball> snowballOriginal){
        List<Snowball> copy = new ArrayList<>();
        for (Snowball snowball : snowballOriginal){
            copy.add(new Snowball(new Position(snowball.getPosition().getRow(), snowball.getPosition().getCol()), snowball.getType()));
        }
        return copy;
    }

    /**
     * Gets the monster instance.
     *
     * @return the monster
     */
    public Monster getMonster() {
        return this.monster;
    }

    /**
     * Gets a copy of the current snowballs.
     *
     * @return a new list containing all snowballs
     */
    public List<Snowball> getSnowballs() {
        return new ArrayList<>(this.snowballs);
    }

    /**
     * Checks if a complete snowman exists on the board.
     *
     * @return true if a complete snowman is found, false otherwise
     */
    public boolean isSnowmanComplete() {
        for (Snowball snowball : snowballs) {
            if (snowball.getType() == SnowballType.BIG_AVERAGE_SMALL) {
                return true;
            }
        }
        return false;
    }

    /**
     * Saves the current game state to history for undo functionality.
     */
    public void saveState() {
        if (currentStateIndex < stateHistory.size() -1) {
            stateHistory = stateHistory.subList(0, currentStateIndex + 1);
        }

        if (stateHistory.size() >= MAX_HISTORY) {
            stateHistory.remove(0);
            currentStateIndex--;
        }

        GameState newState = new GameState(
                copyBoard(this.board),
                new Monster(this.monster.getPosition()),
                copySnowballs(this.snowballs),
                this.levelIndex,
                this.moveCount
        );

        stateHistory.add(newState);
        currentStateIndex++;
    }

    /**
     * Restores the game state from a saved state.
     *
     * @param state the state to restore
     */
    private void restoreState(GameState state){
        this.board = copyBoard(state.getBoard());
        this.monster = state.getMonster();
        this.snowballs = copySnowballs(state.getSnowballs());
        this.levelIndex = state.getLevelIndex();
        this.moveCount = state.getMoveCount();
        notifyView();
    }

    /**
     * Undoes the last move if possible.
     *
     * @return true if undo was successful, false otherwise
     */
    public boolean undoLastMove() {
        if (canUndo()) {
            currentStateIndex--;
            restoreState(stateHistory.get(currentStateIndex));
            redoAvailable++;
            return true;
        }
        return false;
    }

    /**
     * Redoes the last undone move if possible.
     *
     * @return true if redo was successful, false otherwise
     */
    public boolean redoLastMove() {
        if (canRedo()) {
            currentStateIndex++;
            restoreState(stateHistory.get(currentStateIndex));
            redoAvailable--;
            return true;
        }
        return false;
    }

    /**
     * Checks if undo is possible.
     *
     * @return true if undo is available, false otherwise
     */
    public boolean canUndo() {
        return currentStateIndex > 0;
    }

    /**
     * Checks if redo is possible.
     *
     * @return true if redo is available, false otherwise
     */
    public boolean canRedo() {
        return currentStateIndex < stateHistory.size() - 1;
    }
}