package polymorphia;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

public class Polymorphia { // top level game driver
    private static final Logger log = LoggerFactory.getLogger(Polymorphia.class);

    private final Die d6 = new Die(6);                  // six sided die for combat
    private final Maze maze = new Maze();               // maze environment (2x2 by default)
    private final Adventurer adventurer = new Adventurer("Bilbo", 5.0); // adventurer starting health
    private final Creature creature = new Creature("Ogre", 5.0);        // creature starting health

    private boolean over = false; // becomes true when play() finishes

    public Polymorphia() { // populate maze with adventurer and creature
        maze.populate(adventurer, creature);
    }

    public void play() { // main game loop
        log.info("Starting play...");
        int turn = 1;
        while (!maze.isOver() && turn <= 50) {
            String snap = maze.runTurnAndSnapshot(turn, d6); // state of the game after every turn
            log.info("\n{}", snap); // log full snapshot at INFO
            turn++;
        }
        // log end of game + who won
        String winner = (adventurer.getHealth() > 0) ? "Adventurers" : "Creatures";
        log.info("Game over. Winner: {}", winner);
        over = true;
    }

    public boolean isOver() { // true if play() has run to completion
        return over;
    }
}