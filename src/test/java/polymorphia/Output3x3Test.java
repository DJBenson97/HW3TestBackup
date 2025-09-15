package polymorphia;

import org.junit.jupiter.api.Test;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class Output3x3Test {
    @Test
    void printFullRunOn3x3() {
        Maze m = Maze.build3x3(); // 3x3
        Adventurer a = new Adventurer("Aria", 5.0);
        Creature   c = new Creature("Gnasher", 5.0);
        m.populate(a, c);

        Die d6 = new Die(6);
        String snap = "";
        int turn = 1;
        while (!m.isOver() && turn <= 50) {
            snap = m.runTurnAndSnapshot(turn, d6);
            System.out.println(snap);
            System.out.println();
            turn++;
        }
        System.out.println("=== GAME OVER (3x3) ===");
        System.out.println("Winner: " + (a.getHealth() > 0 ? "Adventurers" : "Creatures"));
        assertNotNull(snap);
    }
}