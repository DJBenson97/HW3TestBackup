package polymorphia;

import org.junit.jupiter.api.Test;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

import java.util.Arrays;
import java.util.List;

public class Output3x3ManyCharsTest {

    @Test
    void prints3x3ManyCharactersAndWinner() {
        Maze m = Maze.build3x3();

        // ≥2 adventurers
        Adventurer a1 = new Adventurer("Aria", 5.0);
        Adventurer a2 = new Adventurer("Bryn", 5.0);
        List<Adventurer> adventurers = Arrays.asList(a1, a2);

        // ≥5 creatures
        Creature c1 = new Creature("Gob1", 3.0);
        Creature c2 = new Creature("Gob2", 3.0);
        Creature c3 = new Creature("Gob3", 3.0);
        Creature c4 = new Creature("Bat1", 3.0);
        Creature c5 = new Creature("Bat2", 3.0);
        List<Creature> creatures = Arrays.asList(c1, c2, c3, c4, c5);

        m.populate(adventurers, creatures);

        // Run up to 50 turns, stop early if the game is over
        Die d6 = new Die(6);
        for (int turn = 1; turn <= 50 && !m.isOver(); turn++) {
            String snap = m.runTurnAndSnapshot(turn, d6);
            System.out.println(snap);
            System.out.println();
        }

        System.out.println("=== GAME OVER (3x3, many) ===");

        // Decide winner by scanning the board at the end
        boolean anyAdvAlive = false, anyCreAlive = false;
        for (Room r : m.getRooms()) {
            Adventurer a = r.getAdventurer();
            Creature c = r.getCreature();
            if (a != null && a.getHealth() > 0.0) anyAdvAlive = true;
            if (c != null && c.getHealth() > 0.0) anyCreAlive = true;
        }
        String winner = anyAdvAlive && !anyCreAlive ? "Adventurers"
                        : (!anyAdvAlive && anyCreAlive ? "Creatures"
                        : "Tie");
        System.out.println("Winner: " + winner);
    }
}
