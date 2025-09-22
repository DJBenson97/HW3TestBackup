package polymorphia;

import org.junit.jupiter.api.Test;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MazeTest {

    @Test
    void populateRunTurnAndIsOver() {
        Maze m = new Maze();

        assertTrue(m.isOver()); // before populate: game considered over (no characters)

        Adventurer a = new Adventurer("A", 5.0);
        Creature c = new Creature("C", 5.0);
        m.populate(a, c); // place both characters into random rooms

        assertFalse(m.isOver()); // after populate: game should be in progress

        String t1 = m.runTurnAndSnapshot(1, new Die(6)); // run turn 1
        assertTrue(t1.contains("turn 1")); // snapshot includes turn label

        String t2 = m.runTurnAndSnapshot(2, new Die(6)); // run turn 2
        assertTrue(t2.contains("turn 2")); // snapshot includes turn label

        m.isOver(); // tick the method again (coverage)
    }

    @SuppressWarnings("unchecked")
    private static List<Room> getRooms(Maze m) throws Exception { // reflect private 'rooms'
        Field roomsF = Maze.class.getDeclaredField("rooms");
        roomsF.setAccessible(true);
        return (List<Room>) roomsF.get(m);
    }

    private static Room getRoom(Maze m, String fieldName) throws Exception { // reflect 'nw','ne','sw','se'
        Field f = Maze.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (Room) f.get(m);
    }

    private static void clearAllAdventurers(List<Room> rooms) { // remove all adventurers from all rooms
        for (Room r : rooms) {
            if (r.getAdventurer() != null) r.removeAdventurer();
        }
    }

    private static void clearAllCreatures(List<Room> rooms) throws Exception { // null out all creatures via reflection
        Field creatureF = Room.class.getDeclaredField("creature");
        creatureF.setAccessible(true);
        for (Room r : rooms) {
            creatureF.set(r, null);
        }
    }

    @Test
    void forcesFightBranchTie() throws Exception { // fight path: ar == cr (tie), only clash costs apply
        Maze m = new Maze();
        Adventurer a = new Adventurer("A", 5.0);
        Creature c = new Creature("C", 5.0);
        m.populate(a, c);

        List<Room> rooms = getRooms(m);
        Room nw = getRoom(m, "nw");

        clearAllAdventurers(rooms); // co-locate both in NW
        clearAllCreatures(rooms);
        nw.place(a);
        nw.place(c);

        Die equalDie = new Die(6) { @Override public int roll() { return 3; } }; // fixed tie rolls

        String snap = m.runTurnAndSnapshot(1, equalDie);
        assertTrue(snap.contains("turn 1"));
        assertTrue(snap.contains("Adventurer A(health: 4.5)")); // -0.5 clash
        assertTrue(snap.contains("Creature C(health: 4.5)"));   // -0.5 clash
    }

    @Test
    void forcesFightBranchArGreater() throws Exception { // fight path: ar > cr (creature takes diff, both pay clash)
        Maze m = new Maze();
        Adventurer a = new Adventurer("A", 5.0);
        Creature c = new Creature("C", 5.0);
        m.populate(a, c);

        List<Room> rooms = getRooms(m);
        Room ne = getRoom(m, "ne");

        clearAllAdventurers(rooms); // colocate in NE
        clearAllCreatures(rooms);
        ne.place(a);
        ne.place(c);

        Die seqDie = new Die(6) { // rolls 6 then 1 → diff=5 to creature
            int i = 0; final int[] rolls = {6, 1};
            @Override public int roll() { return rolls[i++ % rolls.length]; }
        };

        String snap = m.runTurnAndSnapshot(2, seqDie);
        assertTrue(snap.contains("turn 2"));
        assertTrue(snap.contains("Adventurer A(health: 4.5)")); // only clash cost
        assertTrue(snap.contains("Creature C(health: 0)"));     // 5 damage + 0.5 clash → clamp to 0
    }

    @Test
    void forcesFightBranchArLess() throws Exception { // fight path: ar < cr (adventurer takes diff, both pay clash)
        Maze m = new Maze();
        Adventurer a = new Adventurer("A", 5.0);
        Creature c = new Creature("C", 5.0);
        m.populate(a, c);

        List<Room> rooms = getRooms(m);
        Room sw = getRoom(m, "sw");

        clearAllAdventurers(rooms); // colocate in SW
        clearAllCreatures(rooms);
        sw.place(a);
        sw.place(c);

        Die seqDie = new Die(6) { // rolls 1 then 6, diff=5 to adventurer
            int i = 0; final int[] rolls = {1, 6};
            @Override public int roll() { return rolls[i++ % rolls.length]; }
        };

        String snap = m.runTurnAndSnapshot(3, seqDie);
        assertTrue(snap.contains("turn 3"));
        assertTrue(snap.contains("Creature C(health: 4.5)")); // only clash cost
        assertTrue(snap.contains("Adventurer A(health: 0)")); // 5 damage + 0.5 clash, clamp to 0
    }

    @Test
    void forcesMoveBranchAndRoomOfCreatureNull() throws Exception { // move path: adventurer alone; no creature anywhere
        Maze m = new Maze();
        Adventurer a = new Adventurer("A", 5.0);
        Creature c = new Creature("C", 5.0);
        m.populate(a, c);

        List<Room> rooms = getRooms(m);
        Room nw = getRoom(m, "nw");

        clearAllAdventurers(rooms); // place only the adventurer in NW
        clearAllCreatures(rooms);
        nw.place(a);

        String snap = m.runTurnAndSnapshot(4, new Die(6)); // triggers move branch
        assertTrue(snap.contains("turn 4"));

        String nwState = nw.toString();
        assertFalse(nwState.contains("Adventurer A("), "Adventurer should have moved out of NW");
    }

    @Test
    void coLocatedButCreatureDead_triggersMoveAndCoversLastOperand() throws Exception { // same room, dead creature = move
        Maze m = new Maze();
        Adventurer a = new Adventurer("A", 5.0);
        Creature c = new Creature("C", 5.0);
        m.populate(a, c);

        List<Room> rooms = getRooms(m);
        Room nw = getRoom(m, "nw");

        clearAllAdventurers(rooms); // colocate in NW
        clearAllCreatures(rooms);
        nw.place(a);
        nw.place(c);

        Field cHealth = Creature.class.getDeclaredField("health"); // kill creature
        cHealth.setAccessible(true);
        cHealth.setDouble(c, 0.0);

        String snap = m.runTurnAndSnapshot(99, new Die(6)); // fight skipped; move executes

        String nwAfter = nw.toString();
        assertFalse(nwAfter.contains("Adventurer A("), "Adventurer should have moved out of NW when creature is dead");
        assertTrue(snap.contains("turn 99"));
    }

    @Test
    void elseIfEvaluatedFalse_adventurerDeadNoMove() throws Exception { // adventurer dead → else-if checked but false
        Maze m = new Maze();
        Adventurer a = new Adventurer("A", 5.0);
        Creature c = new Creature("C", 5.0);
        m.populate(a, c);

        List<Room> rooms = getRooms(m);
        Room nw = getRoom(m, "nw");

        clearAllAdventurers(rooms); // co-locate in NW
        clearAllCreatures(rooms);
        nw.place(a);
        nw.place(c);

        Field aHealth = Adventurer.class.getDeclaredField("health"); // kill adventurer
        aHealth.setAccessible(true);
        aHealth.setDouble(a, 0.0);

        String snap = m.runTurnAndSnapshot(123, new Die(6)); // else-if evaluated → false → no move
        assertTrue(snap.contains("turn 123"));

        String nwAfter = nw.toString();
        assertTrue(nwAfter.contains("Adventurer A(health: 0)"), "Adventurer should remain in NW (dead cannot move)");
    }

    // -------------------------------------------------------------------------
    //                             NEW COVERAGE TESTS
    // -------------------------------------------------------------------------

    @Test
    void roomNames_for3x3_containsAllNine() {
        Maze m = Maze.build3x3();
        List<String> names = m.roomNames();
        assertEquals(9, names.size());
        Set<String> expected = new HashSet<>(Arrays.asList(
                "Northwest", "North", "Northeast",
                "West", "Center", "East",
                "Southwest", "South", "Southeast"
        ));
        assertTrue(names.containsAll(expected));
    }

    @Test
    void moveSkipsWhenRoomHasNoNeighbors() throws Exception {
        Maze m = new Maze();
        Adventurer solo = new Adventurer("Solo", 5.0);

        // Put solo in NW with no creature present
        List<Room> rooms = getRooms(m);
        Room nw = getRoom(m, "nw");
        clearAllAdventurers(rooms);
        clearAllCreatures(rooms);
        nw.place(solo);

        // Brutally remove all neighbors so move loop hits the nbs.isEmpty() guard
        nw.getNeighbors().clear();

        String snap = m.runTurnAndSnapshot(7, new Die(6));
        assertTrue(snap.contains("turn 7"));
        // He should still be in NW and not lose move cost (since no move happened)
        assertEquals(nw, getPrivateCurrentRoomOfAdventurer(m, solo));
        assertEquals(5.0, solo.getHealth());
    }

    @Test
    void privateHelper_currentRoomOf_and_roomOf_coverBothPaths() throws Exception {
        Maze m = new Maze();
        Adventurer a = new Adventurer("Adv", 5.0);
        Creature c = new Creature("Mon", 3.0);

        List<Room> rooms = getRooms(m);
        Room nw = getRoom(m, "nw");
        Room ne = getRoom(m, "ne");

        // Place them
        clearAllAdventurers(rooms);
        clearAllCreatures(rooms);
        nw.place(a);
        ne.place(c);

        // Invoke private currentRoomOf(Adventurer)
        Method cra = Maze.class.getDeclaredMethod("currentRoomOf", polymorphia.characters.Adventurer.class);
        cra.setAccessible(true);
        Object ret1 = cra.invoke(m, a);
        assertEquals(nw, ret1);

        // Remove adventurer and confirm null path
        nw.removeAdventurer();
        Object ret2 = cra.invoke(m, a);
        assertNull(ret2);

        // Invoke private currentRoomOf(Creature)
        Method crc = Maze.class.getDeclaredMethod("currentRoomOf", polymorphia.characters.Creature.class);
        crc.setAccessible(true);
        Object ret3 = crc.invoke(m, c);
        assertEquals(ne, ret3);

        // Clear creature field via reflection and confirm null path
        Field creatureF = Room.class.getDeclaredField("creature");
        creatureF.setAccessible(true);
        creatureF.set(ne, null);
        Object ret4 = crc.invoke(m, c);
        assertNull(ret4);

        // Legacy helpers: roomOfAdventurer / roomOfCreature
        Method roa = Maze.class.getDeclaredMethod("roomOfAdventurer");
        roa.setAccessible(true);
        // Put adventurer back somewhere
        Room sw = getRoom(m, "sw");
        sw.place(a);
        assertEquals(sw, roa.invoke(m));
        sw.removeAdventurer();
        assertNull(roa.invoke(m));

        Method roc = Maze.class.getDeclaredMethod("roomOfCreature");
        roc.setAccessible(true);
        // Put creature back somewhere
        Room se = getRoom(m, "se");
        Field cField = Room.class.getDeclaredField("creature");
        cField.setAccessible(true);
        cField.set(se, c);
        assertEquals(se, roc.invoke(m));
        cField.set(se, null);
        assertNull(roc.invoke(m));
    }

    // Small helper to reach the private currentRoomOf(Adventurer) from tests
    private Room getPrivateCurrentRoomOfAdventurer(Maze m, Adventurer a) throws Exception {
        Method cra = Maze.class.getDeclaredMethod("currentRoomOf", polymorphia.characters.Adventurer.class);
        cra.setAccessible(true);
        return (Room) cra.invoke(m, a);
    }

    // -------------------------------------------------------------------------
    //                     FINAL COVERAGE PATCHES FOR RED LINES
    // -------------------------------------------------------------------------

    @Test
    void fightLoopSkippedWhenAdventurerDead() throws Exception {
        Maze m = new Maze();
        Adventurer a = new Adventurer("DeadOne", 5.0);
        Creature c = new Creature("Enemy", 5.0);
        m.populate(a, c);

        List<Room> rooms = getRooms(m);
        Room nw = getRoom(m, "nw");
        clearAllAdventurers(rooms);
        clearAllCreatures(rooms);
        nw.place(a);
        nw.place(c);

        // Kill adventurer before the fight loop
        Field aHealth = Adventurer.class.getDeclaredField("health");
        aHealth.setAccessible(true);
        aHealth.setDouble(a, 0.0);

        String snap = m.runTurnAndSnapshot(42, new Die(6));
        assertTrue(snap.contains("turn 42"));
        assertTrue(nw.toString().contains("DeadOne(health: 0)"));
    }

    @Test
    void moveLoopSkipsWhenNoRoomFound() throws Exception {
        Maze m = new Maze();
        Adventurer a = new Adventurer("Solo", 5.0);
        Creature c = new Creature("Temp", 5.0);
        m.populate(a, c);

        // Brutally clear both startRoom and currentRoomOf paths
        List<Room> rooms = getRooms(m);
        for (Room r : rooms) r.removeAdventurer(); // remove from all rooms

        String snap = m.runTurnAndSnapshot(77, new Die(6));
        assertTrue(snap.contains("turn 77"));
        // Adventurer still at full health since he never moved
        assertEquals(5.0, a.getHealth());
    }

    // -------------------------------------------------------------------------
    //         EXTRA COVERAGE: randomFreeRoomForAdventurer reflection call
    // -------------------------------------------------------------------------

    @Test
    void randomFreeRoomForAdventurer_returnsEmptySlot() throws Exception {
        Maze m = new Maze();

        // Make sure all adventurer slots are clear
        List<Room> rooms = getRooms(m);
        clearAllAdventurers(rooms);

        Method method = Maze.class.getDeclaredMethod("randomFreeRoomForAdventurer");
        method.setAccessible(true);
        Room result = (Room) method.invoke(m);

        assertNotNull(result);
        // It must be one of the maze’s rooms
        assertTrue(rooms.contains(result));
        // And it must not already contain an adventurer
        assertNull(result.getAdventurer());
    }
}
