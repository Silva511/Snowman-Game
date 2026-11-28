/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LevelLoader {

    /**
     * Loads a level from a file.
     * The file format should be:
     * - First line: two integers (rows cols)
     * - Second line: monster position ("M row col")
     * - Following lines starting with 'B' for snowballs ("B row col type")
     * - Remaining lines: the board map with characters 'X', 'S', or ' '.
     *
     * @param filePath path to the level file
     * @return a Level instance initialized with the data from the file
     * @throws IOException if file reading fails
     */
    public static Level loadLevel(String filePath) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filePath));

        // Read board dimensions
        String[] dimensions = reader.readLine().split(" ");
        int rows = Integer.parseInt(dimensions[0]);
        int cols = Integer.parseInt(dimensions[1]);

        // Read monster position (expected line format: M row col)
        String[] monsterPos = reader.readLine().split(" ");
        int monsterRow = Integer.parseInt(monsterPos[1]);
        int monsterCol = Integer.parseInt(monsterPos[2]);
        Monster monster = new Monster(new Position(monsterRow, monsterCol));

        // Read snowballs while lines start with 'B'
        List<Snowball> snowballs = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null && line.startsWith("B")) {
            String[] parts = line.split(" ");
            int row = Integer.parseInt(parts[1]);
            int col = Integer.parseInt(parts[2]);
            SnowballType type = SnowballType.valueOf(parts[3]);
            snowballs.add(new Snowball(new Position(row, col), type));
        }

        // Read the board map (rows lines)
        List<List<PositionContent>> board = new ArrayList<>();
        // At this point, 'line' contains the first line of the map read in the while loop exit
        for (int i = 0; i < rows; i++) {
            if (i != 0) {
                line = reader.readLine();  // read subsequent lines
            }
            List<PositionContent> row = new ArrayList<>();
            for (int j = 0; j < cols; j++) {
                char c = line.charAt(j);
                switch (c) {
                    case 'X':
                        row.add(PositionContent.BLOCK);
                        break;
                    case 'S':
                        row.add(PositionContent.SNOW);
                        break;
                    case ' ':
                        row.add(PositionContent.NO_SNOW);
                        break;
                    default:
                        row.add(PositionContent.NO_SNOW);  // default fallback
                }
            }
            board.add(row);
        }

        reader.close();

        return new Level(board, monster, snowballs,  0);
    }
}
