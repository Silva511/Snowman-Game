/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LevelCreator {

    /**
     * Creates level 1 of the game with the board, initial monster position,
     * and snowballs.
     *
     * @return an instance of Level configured for level 1
     */
    public static Level createLevel1() {
        PositionContent[][] board = {
                {PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.NO_SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.NO_SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.NO_SNOW, PositionContent.SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.NO_SNOW, PositionContent.NO_SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.NO_SNOW, PositionContent.NO_SNOW, PositionContent.NO_SNOW, PositionContent.NO_SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.NO_SNOW, PositionContent.NO_SNOW, PositionContent.NO_SNOW, PositionContent.NO_SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK}
        };

        List<Snowball> snowballs = new ArrayList<>();
        snowballs.add(new Snowball(new Position(2, 3), SnowballType.SMALL));
        snowballs.add(new Snowball(new Position(3, 5), SnowballType.AVERAGE));
        snowballs.add(new Snowball(new Position(5, 5), SnowballType.BIG));

        return new Level(
                convertToBoard(board),
                new Monster(new Position(8, 3)),
                snowballs,
                1
        );
    }

    /**
     * Creates level 2 of the game with a different board layout,
     * monster and snowballs initial positions.
     *
     * @return an instance of Level configured for level 2
     */
    public static Level createLevel2() {
        PositionContent[][] board = {
                {PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.NO_SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.NO_SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.NO_SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK}
        };

        List<Snowball> snowballs = new ArrayList<>();
        snowballs.add(new Snowball(new Position(2, 6), SnowballType.SMALL));
        snowballs.add(new Snowball(new Position(4, 1), SnowballType.AVERAGE));
        snowballs.add(new Snowball(new Position(7, 7), SnowballType.BIG));

        return new Level(
                convertToBoard(board),
                new Monster(new Position(8, 1)),
                snowballs,
                2
        );
    }

    /**
     * Converts  array of PositionContent into a List of Lists.
     *
     * @param array to convert
     * @return list of lists representation of the board
     */
    private static List<List<PositionContent>> convertToBoard(PositionContent[][] array) {
        List<List<PositionContent>> board = new ArrayList<>();
        for (PositionContent[] row : array) {
            board.add(Arrays.asList(row));
        }
        return board;
    }
}
