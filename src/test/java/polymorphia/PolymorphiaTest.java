package polymorphia;

import org.junit.jupiter.api.Test;
import polymorphia.characters.Creature;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class PolymorphiaTest {

    @Test
    public void testGame() {
        Polymorphia game = new Polymorphia();
        game.play(); // run a full game
        assertTrue(game.isOver()); // after play, game should be marked finished
    }

    @Test
    void isOverBeforeAndAfterPlay() {
        Polymorphia game = new Polymorphia();
        assertFalse(game.isOver()); // before play(): not finished yet
        game.play();                // run game
        assertTrue(game.isOver());  // after play(): finished
    }

    @Test
    void playSkipsLoopImmediatelyWhenMazeAlreadyOver() throws Exception {
        Polymorphia game = new Polymorphia();

        Field creatureF = Polymorphia.class.getDeclaredField("creature"); // access private creature
        creatureF.setAccessible(true);
        Creature creature = (Creature) creatureF.get(game);

        Field cHealth = polymorphia.characters.Creature.class.getDeclaredField("health"); // kill creature
        cHealth.setAccessible(true);
        cHealth.setDouble(creature, 0.0);

        game.play(); // loop skipped immediately since maze.isOver() == true
        assertTrue(game.isOver());
    }

    @Test
    void playSkipsLoopBecauseTurnExceedsLimit() throws Exception { // cover right hand operand of while (turn <= 50)
        class NeverEndingMaze extends Maze { // fake maze: never ends
            @Override public boolean isOver() { return false; } // always false
            @Override public String runTurnAndSnapshot(int turn, Die d6) {
                return "turn " + turn; // minimal output for each turn
            }
        }

        Polymorphia game = new Polymorphia();

        Field mazeF = Polymorphia.class.getDeclaredField("maze"); // replace game.maze with NeverEndingMaze
        mazeF.setAccessible(true);
        mazeF.set(game, new NeverEndingMaze());

        game.play(); // runs until turn > 50, then exits loop
        assertTrue(game.isOver());
    }
}