package polymorphia;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

/**
 * Top-level game driver.
 *
 * DI path: use the (Die, Maze, Adventurer, Creature) constructor.
 * Back-compat: no-arg constructor builds defaults to satisfy existing tests.
 */
public class Polymorphia {
    private static final Logger log = LoggerFactory.getLogger(Polymorphia.class);

    private final Die d6;
    private final Maze maze;
    private final Adventurer adventurer;
    private final Creature creature;

    private boolean over = false;

    /** DI constructor (preferred). */
    public Polymorphia(Die d6, Maze maze, Adventurer adventurer, Creature creature) {
        this.d6 = d6;
        this.maze = maze;
        this.adventurer = adventurer;
        this.creature = creature;
        if (this.maze != null && this.adventurer != null && this.creature != null) {
            this.maze.populate(this.adventurer, this.creature);
        }
    }

    /** Backward-compatible default constructor for existing tests. */
    public Polymorphia() {
        this(new Die(6), new Maze(), new Adventurer("Bilbo", 5.0), new Creature("Ogre", 5.0));
    }

    public void play() {
        log.info("Starting play...");
        int turn = 1;
        while (!maze.isOver() && turn <= 50) {
            String snap = maze.runTurnAndSnapshot(turn, d6);
            log.info("\n{}", snap);
            turn++;
        }
        String winner = (adventurer.getHealth() > 0) ? "Adventurers" : "Creatures";
        log.info("Game over. Winner: {}", winner);
        over = true;
    }

    public boolean isOver() {
        return over;
    }
}
