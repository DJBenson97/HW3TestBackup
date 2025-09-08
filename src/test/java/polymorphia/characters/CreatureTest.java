package polymorphia.characters;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreatureTest {

    @Test
    public void testConstructor() {
        Creature hero = new Creature("Orc");
        assertEquals("Orc", hero.getName());
        assertEquals(Character.DEFAULT_INITIAL_HEALTH, hero.getHealth());
    }
}