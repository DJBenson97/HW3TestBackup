package polymorphia;

import org.junit.jupiter.api.Test;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class Output2x2Test {
    @Test
    void printFullRunOn2x2() {
        Maze m = new Maze(); // 2x2
        Adventurer a = new Adventurer("Alice", 5.0);
        Creature   c = new Creature("Chomper", 5.0);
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
        System.out.println("=== GAME OVER (2x2) ===");
        System.out.println("Winner: " + (a.getHealth() > 0 ? "Adventurers" : "Creatures"));
        assertNotNull(snap);
    }
}