/*
Autor: Evandro Rocha(nº 24590) e José Castigo(nº 18217)
 */
package pt.ipbeja.po2.snowman.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BoardModelTest {

    private BoardModel boardModel;

    // Função para converter array em List<List<>> mutável
    private static List<List<PositionContent>> convertToBoard(PositionContent[][] array) {
        List<List<PositionContent>> board = new ArrayList<>();
        for (PositionContent[] row : array) {
            board.add(new ArrayList<>(Arrays.asList(row)));
        }
        return board;
    }

    private Monster monster;
    private List<Snowball> snowballs;

    @BeforeEach
    public void setup() {
        // Tabuleiro simples com neve em posições centrais e blocos nas bordas
        PositionContent[][] boardArray = {
                {PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW},
                {PositionContent.BLOCK, PositionContent.SNOW, PositionContent.SNOW, PositionContent.SNOW},
                {PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK, PositionContent.BLOCK}
        };

        monster = new Monster(new Position(2, 3));  // posição inicial do monstro (linha 2, coluna 2)

        // Criar bolas pequenas e médias nas posições iniciais para testar empurrar
        snowballs = new ArrayList<>();

        boardModel = new BoardModel(
                convertToBoard(boardArray),
                monster,
                snowballs,
                0
        );
    }

    @Test
    public void testMonsterToTheLeft() {
        // Move o monstro para a esquerda numa posição livre (neve)
        boardModel.moveMonster(Direction.LEFT);
        assertEquals(new Position(2, 2), boardModel.getMonster().getPosition(),
                "Monstro deve mover para a esquerda em posição livre");
    }

    @Test
    public void testCreateAverageSnowball() {
        snowballs.add(new Snowball(new Position(2, 2), SnowballType.SMALL));

        boardModel = new BoardModel(
                boardModel.getState().getBoard(),
                monster,
                snowballs,
                0
        );

        // Move o monstro para a esquerda, empurrando bola pequena sobre neve
        boardModel.moveMonster(Direction.LEFT);

        Snowball snowball = boardModel.getSnowballs().get(0);
        assertEquals(SnowballType.AVERAGE, snowball.getType(),
                "Bola pequena deve crescer para média ao ser empurrada sobre neve");
    }

    @Test
    public void testCreateBigSnowball() {
        snowballs.add(new Snowball(new Position(2, 2), SnowballType.AVERAGE));

        boardModel = new BoardModel(
                boardModel.getState().getBoard(),
                monster,
                snowballs,
                0
        );

        // Move o monstro para baixo, empurrando a bola pequena para cima da bola média
        boardModel.moveMonster(Direction.LEFT);
        Snowball snowball = boardModel.getSnowballs().get(0);

        assertEquals(SnowballType.BIG, snowball.getType(),
                "Bola média empurrada deve crescer para grande");
    }

    @Test
    public void testMaintainBigSnowball() {
        snowballs.add(new Snowball(new Position(2, 2), SnowballType.BIG));

        boardModel = new BoardModel(
                boardModel.getState().getBoard(),
                monster,
                snowballs,
                0
        );

        // Move o monstro para a esquerda, empurrando Grande pequena sobre neve
        boardModel.moveMonster(Direction.LEFT);

        Snowball snowball = boardModel.getSnowballs().get(0);
        assertEquals(SnowballType.BIG, snowball.getType(),
                "Bola grande deve manter tamanho ao ser empurrada sobre neve");
    }

    @Test
    public void testAverageBigSnowman() {
        snowballs.add(new Snowball(new Position(2, 2), SnowballType.AVERAGE));
        snowballs.add(new Snowball(new Position(2, 1), SnowballType.BIG));

        boardModel = new BoardModel(
                boardModel.getState().getBoard(),
                monster,
                snowballs,
                0
        );

        // Move o monstro para a esquerda, empurrando Grande pequena sobre neve
        boardModel.moveMonster(Direction.LEFT);

        Snowball snowball = boardModel.getSnowballs().get(0);
        assertEquals(SnowballType.BIG_AVERAGE, snowball.getType(),
                "Deve existir um boneco incompleto (BIG_AVERAGE) após empilhar bola média sobre grande");
    }

    @Test
    public void testCompleteSnowman() {
        snowballs.add(new Snowball(new Position(2, 2), SnowballType.SMALL));
        snowballs.add(new Snowball(new Position(2, 1), SnowballType.BIG_AVERAGE));

        boardModel = new BoardModel(
                boardModel.getState().getBoard(),
                monster,
                snowballs,
                0
        );

        // Move o monstro para a esquerda, empurrando Grande pequena sobre neve
        boardModel.moveMonster(Direction.LEFT);

        Snowball snowball = boardModel.getSnowballs().get(0);
        assertEquals(SnowballType.BIG_AVERAGE_SMALL, snowball.getType(), "Deve existir um boneco completo após empilhar bola pequena sobre média e grande");
    }
}
