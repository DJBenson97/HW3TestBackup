package polymorphia.characters;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreatureTest {

    @Test
    public void testConstructor() {
        Creature hero = new Creature("Orc", 5.0);
        assertEquals("Orc", hero.getName());
        assertEquals(5.0, hero.getHealth());
    }

    @Test
    void getHealth_usesSuperWhenLower() {
        // Default constructor starts at 3.0 (via Character)
        Creature c = new Creature("Bat"); // super=3.0, private=3.0
        c.loseHealth(1.0);                // super becomes 2.0; private field unchanged
        assertEquals(2.0, c.getHealth()); // executes the Math.min(...) line
    }

    @Test
    void isCreature_returnsTrue() {
        assertTrue(new Creature("Imp").isCreature());
    }
}
