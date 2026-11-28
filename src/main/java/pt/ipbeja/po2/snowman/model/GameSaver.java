/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GameSaver {

    /**
     * Saves the current game state to a file.
     * The file extension ".snow" is automatically appended if missing.
     *
     * @param state the current GameState to be saved
     * @param file  the file where the game state will be saved
     * @throws IOException if an I/O error occurs during saving
     */
    public static void save(GameState state, File file) throws IOException {
        if (!file.getName().toLowerCase().endsWith(".snow")) {
            file = new File(file.getAbsolutePath() + ".snow");
        }

        try (PrintWriter writer = new PrintWriter(file)) {
            // 1. Board
            writer.println("=== BOARD ===");
            for (List<PositionContent> row : state.getBoard()) {
                for (PositionContent content : row) {
                    writer.print(GameRecorder.contentToChar(content));
                }
                writer.println();
            }

            // 2. Monster
            writer.println("\n=== MONSTER ===");
            writer.println(state.getMonster().getPosition().getRow() + "," +
                    state.getMonster().getPosition().getCol());

            // 3. Snowballs
            writer.println("\n=== SNOWBALLS ===");
            for (Snowball snowball : state.getSnowballs()) {
                writer.println(
                        snowball.getPosition().getRow() + "," +
                                snowball.getPosition().getCol() + "," +
                                snowball.getType()
                );
            }

            // 4. Metadata (level and moves)
            writer.println("\n=== META ===");
            writer.println("Level: " + state.getLevelIndex());
            writer.println("Moves: " + state.getMoveCount());
        } catch (IOException e) {
            System.err.println("Critical failure while saving: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Loads the game state from a given file.
     * Parses the file sections for board, monster, snowballs, and metadata.
     *
     * @param file the file to load the game state from
     * @return the loaded GameState object
     * @throws IOException if there is an error reading or parsing the file
     */
    public static GameState load(File file) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            List<List<PositionContent>> board = new ArrayList<>();
            Monster monster = null;
            List<Snowball> snowballs = new ArrayList<>();
            int levelIndex = 0;
            int moveCount = 0;
            String line;
            String section = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("=== ") && line.endsWith(" ===")) {
                    section = line;
                    continue;
                }

                switch (section) {
                    case "=== BOARD ===":
                        List<PositionContent> row = new ArrayList<>();
                        for (int i = 0; i < line.length(); i++) {
                            char c = line.charAt(i);
                            row.add(charToContent(c));
                        }
                        board.add(row);
                        break;

                    case "=== MONSTER ===":
                        String[] monsterParts = line.split(",");
                        if (monsterParts.length == 2) {
                            try {
                                int row1 = Integer.parseInt(monsterParts[0].trim());
                                int col = Integer.parseInt(monsterParts[1].trim());
                                monster = new Monster(new Position(row1, col));
                            } catch (NumberFormatException e) {
                                throw new IOException("Invalid monster position format");
                            }
                        }
                        break;

                    case "=== SNOWBALLS ===":
                        String[] ballParts = line.split(",");
                        if (ballParts.length == 3) {
                            try {
                                int row1 = Integer.parseInt(ballParts[0].trim());
                                int col = Integer.parseInt(ballParts[1].trim());
                                String typeStr = ballParts[2].trim().toUpperCase();
                                SnowballType type = SnowballType.valueOf(typeStr);
                                snowballs.add(new Snowball(new Position(row1, col), type));
                            } catch (NumberFormatException e) {
                                throw new IOException("Invalid snowball format");
                            } catch (IllegalArgumentException e) {
                                throw new IOException("Invalid snowball type: " + ballParts[2]);
                            }
                        }
                        break;

                    case "=== META ===":
                        if (line.startsWith("Level: ")) {
                            try {
                                levelIndex = Integer.parseInt(line.substring(7).trim());
                            } catch (NumberFormatException e) {
                                throw new IOException("Invalid level format");
                            }
                        } else if (line.startsWith("Moves: ")) {
                            try {
                                moveCount = Integer.parseInt(line.substring(7).trim());
                            } catch (NumberFormatException e) {
                                throw new IOException("Invalid move count format");
                            }
                        }
                        break;
                }
            }

            if (board.isEmpty()) {
                throw new IOException("Board not found in the file");
            }
            if (monster == null) {
                throw new IOException("Monster position not found");
            }

            return new GameState(board, monster, snowballs, levelIndex, moveCount);
        }
    }

    /**
     * Converts a character to its corresponding PositionContent enum value.
     *
     * @param c the character to convert
     * @return the PositionContent corresponding to the character
     */
    private static PositionContent charToContent(char c) {
        if (c == 'X') {
            return PositionContent.BLOCK;
        } else if (c == 'S') {
            return PositionContent.SNOW;
        } else if (c == '☃') {
            return PositionContent.SNOWMAN;
        } else {
            return PositionContent.NO_SNOW;
        }
    }

}
