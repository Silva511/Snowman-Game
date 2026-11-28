/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class GameRecorder {

    /**
     * Generates a completion report file with the final game state and move history.
     * The report is saved in the "reports" directory with a timestamped filename.
     *
     * @param state       the current state of the game to record
     * @param moveHistory the list of moves made during the game
     * @throws IOException if an I/O error occurs during writing the report
     */
    public static void recordCompletion(GameState state, List<String> moveHistory) throws IOException {
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String filename = "snowman" + timestamp + ".txt"; // Format: snowmanYYYYMMDDHHMMSS.txt

        // Checks if the reports directory exists; creates it if it doesn't
        File reportsDir = new File("reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdir();
        }

        File reportFile = new File(reportsDir, filename);

        try (PrintWriter writer = new PrintWriter(reportFile)) {
            // 1. Map used in the game
            writer.println("=== MAP ===");
            writer.println("Legend: X = Block | S = Snow | ☃ = Snowman | M = Monster | Space = Empty ground\n");

            // Temporary matrix to store the map contents
            char[][] finalMap = new char[state.getBoard().size()][state.getBoard().get(0).size()];

            // Fill the map with static board elements
            for (int row = 0; row < state.getBoard().size(); row++) {
                for (int col = 0; col < state.getBoard().get(row).size(); col++) {
                    finalMap[row][col] = contentToChar(state.getBoard().get(row).get(col));
                }
            }

            // Add monster (M), overwriting the cell content
            Position monsterPos = state.getMonster().getPosition();
            finalMap[monsterPos.getRow()][monsterPos.getCol()] = 'M';

            // Add snowman (☃), overwriting snow or ground
            state.getSnowballs().stream()
                    .filter(s -> s.getType() == SnowballType.BIG_AVERAGE_SMALL)
                    .findFirst()
                    .ifPresent(snowman -> {
                        Position pos = snowman.getPosition();
                        finalMap[pos.getRow()][pos.getCol()] = '☃';
                    });

            // Print the final map to the report
            for (char[] row : finalMap) {
                writer.println(new String(row));
            }

            // 2. Move history panel
            writer.println("\n=== MOVE HISTORY ===");
            for (String move : moveHistory) {
                writer.println(move);
            }

            // 3. Total number of moves made
            writer.println("\n=== TOTAL MOVES ===");
            writer.println(state.getMoveCount());

            // 4. Position of the snowman
            writer.println("\n=== SNOWMAN POSITION ===");
            state.getSnowballs().stream()
                    .filter(s -> s.getType() == SnowballType.BIG_AVERAGE_SMALL)
                    .findFirst()
                    .ifPresent(s -> writer.println("(" + s.getPosition().getRow() + "," + s.getPosition().getCol() + ")"));

            // 5. Date and time of the report generation
            writer.println("\n=== DATE AND TIME ===");
            writer.println(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        }
    }

    /**
     * Converts a PositionContent enum value to the corresponding character for the map representation.
     *
     * @param content the PositionContent value to convert
     * @return the character representing the content on the map
     */
    public static char contentToChar(PositionContent content) {
        if (content == PositionContent.BLOCK) {
            return 'X';
        } else if (content == PositionContent.SNOW) {
            return 'S';
        } else if (content == PositionContent.SNOWMAN) {
            return '☃';
        } else {
            return ' '; // NO_SNOW or empty ground
        }
    }
}
