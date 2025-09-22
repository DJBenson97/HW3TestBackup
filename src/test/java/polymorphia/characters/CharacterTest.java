package polymorphia.characters;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import polymorphia.Room;
import polymorphia.Die;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class CharacterTest {

    Character joe;

    @BeforeEach
    void setUp() {
        joe = new Adventurer("Joe");
    }

    // --- Your original tests ---
    @Test
    void testToString() {
        System.out.println(joe);
        assertTrue(joe.toString().contains("Joe"));
    }

    @Test
    void isAlive() {
        assertTrue(joe.isAlive());
    }

    @Test
    void testLoseHealthAndDeath() {
        joe.loseHealth(2.0);
        assertEquals(Character.DEFAULT_INITIAL_HEALTH - 2.0, joe.getHealth());

        joe.loseHealth(2.0);
        assertFalse(joe.isAlive());
    }

    @Test
    void testFightingMandatoryLossOfHalfAPoint() {
        Creature ogre = new Creature("Ogre");
        double joeHealthBeforeFight = joe.getHealth();
        joe.fight(ogre);
        System.out.println("After the fight, Joe's health is: " + joe.getHealth());
        assertTrue(joe.getHealth() <= joeHealthBeforeFight - Character.HEALTH_LOST_IN_FIGHT_REGARDLESS_OF_OUTCOME);
    }

    @Test
    void testMovingRoomLossOfQuarterPoint() {
        Room currentRoom = new Room("currentRoom");
        Room newRoom = new Room("newRoom");
        currentRoom.addNeighbor(newRoom);
        joe.enterRoom(currentRoom);

        // Since nothing is in the current room with Joe, he should move to the new room
        joe.doAction();

        System.out.println("After moving rooms, Joe's health is: " + joe.getHealth());
        assertEquals(Character.DEFAULT_INITIAL_HEALTH - Character.HEALTH_LOST_IN_MOVING_ROOMS, joe.getHealth());
        assertEquals(newRoom, joe.getCurrentLocation());
    }

    // --- Added earlier coverage helpers ---
    @Test
    void loseHealth_earlyReturnWhenAlreadyDead() {
        Adventurer a = new Adventurer("A", 1.0);
        a.loseHealth(1.0);          // dies, clamped to 0
        assertEquals(0.0, a.getHealth());

        // Early-return branch: should do nothing
        a.loseHealth(0.5);
        assertEquals(0.0, a.getHealth());
    }

    @Test
    void baseCharacterFlags_areFalse() {
        Character base = new Character("Base");
        assertFalse(base.isAdventurer()); // covers default false branch
        assertFalse(base.isCreature());   // covers default false branch
    }

    @Test
    void fight_elseIfBranch_whenOpponentRollsHigher() {
        Adventurer a = new Adventurer("Aria", 5.0);
        Creature   c = new Creature("Chomper", 3.0);

        // Force myRoll=1, theirRoll=6 so we hit the else-if (theirRoll > myRoll)
        a.die = new Die(6) {
            int i = 0; final int[] rolls = {1, 6};
            @Override public int roll() { return rolls[i++ % rolls.length]; }
        };

        a.fight(c);

        // Aria takes 5 diff + 0.5 clash (clamped at 0). Creature only pays the 0.5 clash.
        assertEquals(0.0, a.getHealth());
        assertEquals(2.5, c.getHealth());
    }

    @Test
    void doAction_returnsImmediatelyWhenDead() {
        Adventurer dead = new Adventurer("Dead", 0.0);
        dead.doAction(); // should simply return
        assertEquals(0.0, dead.getHealth());
    }

    @Test
    void doAction_returnsWhenNoCurrentLocation() {
        Adventurer a = new Adventurer("Wanderer", 5.0);
        a.doAction(); // currentLocation is null → return
        assertEquals(5.0, a.getHealth());
    }

    @Test
    void doAction_withLiveCreatureTriggersFightPath() {
        Adventurer a = new Adventurer("Fighter", 5.0);
        Creature   c = new Creature("Bat", 3.0);

        Room arena = new Room("Arena");
        arena.place(c);     // live creature present
        a.enterRoom(arena);

        // Tie rolls → fight path executes; only clash damage
        a.die = new Die(6) { @Override public int roll() { return 3; } };

        a.doAction();

        assertEquals(4.5, a.getHealth()); // -0.5 clash
        assertEquals(2.5, c.getHealth()); // -0.5 clash
    }

    @Test
    void doAction_withNoCreatureMovesAndPaysQuarter() {
        Adventurer a = new Adventurer("Mover", 5.0);
        Room r1 = new Room("R1");
        Room r2 = new Room("R2");
        r1.connect(r2);

        a.enterRoom(r1);  // no creature in room
        a.doAction();     // should move and pay 0.25

        assertEquals(4.75, a.getHealth());
        assertNotNull(a.getCurrentLocation());
        assertTrue(a.getCurrentLocation() == r1 || a.getCurrentLocation() == r2);
    }

    // --- NEW: hit isAdventurer() == false path ---
    @Test
    void doAction_onCreature_doesNothingButEvaluatesFalseBranch() {
        Creature c = new Creature("Orc", 3.0);
        Room lair = new Room("Lair");
        c.enterRoom(lair);            // alive creature with a location
        double before = c.getHealth();
        c.doAction();                 // isAdventurer() == false → no action
        assertEquals(before, c.getHealth());
        assertEquals(lair, c.getCurrentLocation());
    }

    // --- NEW: creature present but dead → boolean computed false, move path runs ---
    @Test
    void doAction_adventurerWithDeadCreatureMoves() throws Exception {
        Adventurer a = new Adventurer("Hero", 5.0);
        Creature dead = new Creature("Zombie", 3.0);

        Room r1 = new Room("R1");
        Room r2 = new Room("R2");
        r1.connect(r2);

        // Put a dead creature in the adventurer's room
        r1.place(dead);
        Field hf = Creature.class.getDeclaredField("health");
        hf.setAccessible(true);
        hf.setDouble(dead, 0.0); // dead creature present

        a.enterRoom(r1);

        a.doAction(); // should see creature present but dead → move branch

        assertEquals(4.75, a.getHealth());       // paid 0.25 for moving
        assertNotEquals(r1, a.getCurrentLocation());
    }
}
