package polymorphia;

import org.junit.jupiter.api.Test;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;
import polymorphia.characters.Character;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    @Test
    void connectionsAndOccupancyAndToString() {
        Room a = new Room("A");
        Room b = new Room("B");

        a.connect(b); // connect is bidirectional
        assertTrue(a.getNeighbors().contains(b));
        assertTrue(b.getNeighbors().contains(a));

        Adventurer adv = new Adventurer("Bilbo", 5.0); // place adventurer
        Creature cre = new Creature("Ogre", 5.0);      // place creature
        a.place(adv);
        a.place(cre);

        assertEquals("Bilbo", a.getAdventurer().getName());
        assertEquals("Ogre", a.getCreature().getName());
        assertTrue(a.hasBothAlive()); // both alive → true

        String s = a.toString(); // string should mention both characters
        assertTrue(s.contains("Adventurer Bilbo"));
        assertTrue(s.contains("Creature Ogre"));

        a.removeAdventurer(); // remove adventurer, move them to B
        b.place(adv);
        assertFalse(a.hasBothAlive());
        assertFalse(a.hasAdventurerOnlyAlive());
        assertTrue(b.hasAdventurerOnlyAlive());

        List<Room> ns = a.getNeighbors(); // neighbor list size should be 1
        assertEquals(1, ns.size());
    }

    @Test
    void nameGetter() {
        Room r = new Room("Alpha");
        assertEquals("Alpha", r.getName()); // covers getter
    }

    @Test
    void connectNullSelfAndDuplicate() {
        Room a = new Room("A");
        Room b = new Room("B");

        a.connect(null); // null ignored
        a.connect(a);    // self ignored

        a.connect(b); // first connect works
        assertTrue(a.getNeighbors().contains(b));
        assertTrue(b.getNeighbors().contains(a));

        a.connect(b); // duplicate ignored
        assertEquals(1, a.getNeighbors().size());
        assertEquals(1, b.getNeighbors().size());
    }

    @Test
    void alivePredicates_allCases() throws Exception {
        Room r = new Room("R");
        Adventurer adv = new Adventurer("A", 5.0);
        Creature cre = new Creature("C", 5.0);

        r.place(adv);
        r.place(cre);
        assertTrue(r.hasBothAlive()); // both alive

        Field ch = Creature.class.getDeclaredField("health"); // kill creature
        ch.setAccessible(true);
        ch.setDouble(cre, 0.0);
        assertFalse(r.hasBothAlive());
        assertTrue(r.hasAdventurerOnlyAlive()); // adventurer alive, creature dead

        Field ah = Adventurer.class.getDeclaredField("health"); // kill adventurer too
        ah.setAccessible(true);
        ah.setDouble(adv, 0.0);
        assertFalse(r.hasBothAlive());
        assertFalse(r.hasAdventurerOnlyAlive()); // both dead
    }

    @Test
    void nullOccupantsPredicates() throws Exception {
        Room r = new Room("Nulls");
        Adventurer adv = new Adventurer("A", 5.0);
        Creature cre = new Creature("C", 5.0);

        r.place(cre); // creature only, adventurer null
        assertFalse(r.hasBothAlive());
        assertFalse(r.hasAdventurerOnlyAlive());

        Field creatureF = Room.class.getDeclaredField("creature"); // clear creature
        creatureF.setAccessible(true);
        creatureF.set(r, null);

        r.place(adv); // adventurer only, creature null
        assertFalse(r.hasBothAlive());
        assertTrue(r.hasAdventurerOnlyAlive());
    }

    @Test
    void adventurerOnlyFalseWhenCreatureAlive() { // adventurer alive but creature also alive = false
        Room r = new Room("R2");
        Adventurer adv = new Adventurer("A", 5.0);
        Creature cre = new Creature("C", 5.0);
        r.place(adv);
        r.place(cre);

        assertFalse(r.hasAdventurerOnlyAlive()); // fails because creature alive
    }

    // -------------------------------------------------------------------------
    //                  NEW TESTS TO COVER RED LINES
    // -------------------------------------------------------------------------

    @Test
    void getRandomNeighbor_empty_returnsSelf() {
        Room r = new Room("Solo");
        assertSame(r, r.getRandomNeighbor());
    }

    @Test
    void getRandomNeighbor_withNeighbor_returnsNeighbor() {
        Room a = new Room("A");
        Room b = new Room("B");
        a.connect(b);

        Room chosen = a.getRandomNeighbor();
        assertTrue(chosen == a || chosen == b);
    }

    @Test
    void enter_nullDoesNothing() {
        Room r = new Room("NullRoom");
        r.enter(null); // should not throw
        assertNull(r.getAdventurer());
        assertNull(r.getCreature());
    }

    @Test
    void enter_assignsAdventurerOrCreature() {
        Room r = new Room("Arena");
        Adventurer adv = new Adventurer("Alice", 5.0);
        Creature cre = new Creature("Orc", 3.0);

        r.enter(adv);
        assertEquals(adv, r.getAdventurer());
        assertNull(r.getCreature());

        r.enter(cre);
        assertEquals(cre, r.getCreature());
        assertEquals(adv, r.getAdventurer()); // adventurer still present
    }

    @Test
    void enter_assignsCreatureBranchDirectly() {
        Room r = new Room("MonsterLair");
        Creature cre = new Creature("Goblin", 3.0);

        r.enter(cre); // force creature branch
        assertEquals(cre, r.getCreature());
        String s = r.toString();
        assertTrue(s.contains("Creature Goblin"));
    }
}
