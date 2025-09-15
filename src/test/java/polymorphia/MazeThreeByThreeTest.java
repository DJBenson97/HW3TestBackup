package polymorphia;

import org.junit.jupiter.api.Test;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MazeThreeByThreeTest {

    @Test
    void builds3x3AndRunsAFewTurnsWithManyCharacters() {
        // Build 3x3 layout (NEW API)
        Maze m = Maze.build3x3();

        // ≥ 2 Adventurers, ≥ 5 Creatures (NEW roster populate)
        var advs = List.of(
                new Adventurer("Aria", 5.0),
                new Adventurer("Bryn", 5.0)
        );
        var mobs = List.of(
                new Creature("Gob1", 3.0),
                new Creature("Gob2", 3.0),
                new Creature("Gob3", 3.0),
                new Creature("Bat1", 3.0),
                new Creature("Bat2", 3.0)
        );

        m.populate(advs, mobs);

        // Run a few turns; just assert snapshot contains a turn header (no exceptions)
        Die d6 = new Die(6);
        String snap = "";
        for (int t = 1; t <= 3; t++) {
            snap = m.runTurnAndSnapshot(t, d6);
            assertTrue(snap.contains("Polymorphia MAZE: turn " + t));
        }
        assertNotNull(snap);
    }
}