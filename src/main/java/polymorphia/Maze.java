package polymorphia;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Maze controller; handles placement, turns, and rules.
 *
 * DI path:
 *   - Prefer the (List<Room>, Random) constructor from tests/bootstraps.
 *
 * Back-compat for existing tests:
 *   - Keep a no-arg constructor that builds a default 2x2 layout.
 *   - Keep static build3x3().
 *   - Keep private field names that tests reflect on: rand, nw, ne, sw, se.
 *   - Keep private helper names: randomFreeRoomForAdventurer/Creature, roomOfAdventurer/Creature.
 */
public class Maze {
    public static final double MOVE_COST  = 0.25;  // health lost when adventurer moves
    public static final double CLASH_COST = 0.5;   // health both lose after a fight turn

    private static final Logger log = LoggerFactory.getLogger(Maze.class);

    // Tests reflect this exact field name:
    private final Random rand;       // RNG for placement/movement

    // Legacy 2x2 named rooms (tests may reflect these). Only guaranteed in no-arg ctor.
    private Room nw, ne, sw, se;

    // Fixed order for deterministic rendering
    private List<Room> rooms;

    // Legacy single actor fields (still used by older tests)
    private Adventurer adventurer;
    private Creature creature;

    /** DI constructor. Prefer this from tests/bootstraps. */
    public Maze(List<Room> rooms, Random rand) {
        this.rooms = rooms;
        this.rand = rand;
        // In DI path, legacy 2x2 fields may not be applicable. Leave null; tests only reflect in default path.
        this.nw = null; this.ne = null; this.sw = null; this.se = null;
    }

    /** Backward-compatible default: builds a 2x2 maze with an internal RNG and named fields. */
    public Maze() {
        this.rand = new Random();
        // 2x2 rooms
        this.nw = new Room("Northwest");
        this.ne = new Room("Northeast");
        this.sw = new Room("Southwest");
        this.se = new Room("Southeast");
        // wire 2x2
        nw.connect(ne);  // top row
        nw.connect(sw);  // left column
        ne.connect(se);  // right column
        sw.connect(se);  // bottom row
        this.rooms = Arrays.asList(nw, ne, sw, se);
    }

    /** Backward-compatible factory for a 3x3 layout. */
    public static Maze build3x3() {
        Random rand = new Random();
        Room nw = new Room("Northwest");
        Room n  = new Room("North");
        Room ne = new Room("Northeast");
        Room w  = new Room("West");
        Room c  = new Room("Center");
        Room e  = new Room("East");
        Room sw = new Room("Southwest");
        Room s  = new Room("South");
        Room se = new Room("Southeast");

        // horizontal
        nw.connect(n);   n.connect(ne);
        w.connect(c);    c.connect(e);
        sw.connect(s);   s.connect(se);
        // vertical
        nw.connect(w);   w.connect(sw);
        n.connect(c);    c.connect(s);
        ne.connect(e);   e.connect(se);

        List<Room> rooms = Arrays.asList(nw, n, ne, w, c, e, sw, s, se);
        return new Maze(rooms, rand);
    }

    // ---------- Population (single) ----------
    public void populate(Adventurer a, Creature c) {
        this.adventurer = a;
        this.creature = c;
        randomFreeRoomForAdventurer().place(a);
        randomFreeRoomForCreature().place(c);
    }

    // ---------- Population (lists) ----------
    public void populate(List<Adventurer> adventurers, List<Creature> creatures) {
        for (Adventurer a : adventurers) randomFreeRoomForAdventurer().place(a);
        for (Creature c : creatures)     randomFreeRoomForCreature().place(c);
        this.adventurer = null;
        this.creature = null;
    }

    // Tests expect these private helper names/signatures:
    private Room randomFreeRoomForAdventurer() {
        while (true) {
            Room r = rooms.get(rand.nextInt(rooms.size()));
            if (r.getAdventurer() == null) return r;
        }
    }
    private Room randomFreeRoomForCreature() {
        while (true) {
            Room r = rooms.get(rand.nextInt(rooms.size()));
            if (r.getCreature() == null) return r;
        }
    }

    // ---------- Game over logic ----------
    public boolean isOver() { // game ends when either all the Adventurers or all the Creatures die
        boolean anyAdvAlive = false;
        boolean anyCreAlive = false;
        for (Room r : rooms) {
            Adventurer a = r.getAdventurer();
            Creature   c = r.getCreature();
            if (a != null && a.getHealth() > 0.0) anyAdvAlive = true;
            if (c != null && c.getHealth() > 0.0) anyCreAlive = true;
            if (anyAdvAlive && anyCreAlive) return false;
        }
        return true; // one side (or both) has no living members
    }

    // ---------- Turn processing ----------
    public String runTurnAndSnapshot(int turnNumber, Die d6) {
        // Snapshot who/where at the START of the turn
        List<Adventurer> advAtStart = new ArrayList<>();
        Map<Adventurer, Room> startRoom = new HashMap<>();
        Set<Adventurer> hadLiveCreatureAtStart = new HashSet<>();

        for (Room r : rooms) {
            Adventurer a = r.getAdventurer();
            if (a != null) {
                advAtStart.add(a);
                startRoom.put(a, r);
                Creature c = r.getCreature();
                if (a.getHealth() > 0.0 && c != null && c.getHealth() > 0.0) {
                    hadLiveCreatureAtStart.add(a); // this adventurer starts the turn in a fight
                }
            }
        }

        // Fights (only those who had a live creature in room at START of turn)
        for (Adventurer a : advAtStart) {
            if (!hadLiveCreatureAtStart.contains(a)) continue;
            if (a.getHealth() <= 0.0) continue;
            Room r = startRoom.get(a);
            if (r == null) continue;

            Creature c = r.getCreature();
            if (c == null || c.getHealth() <= 0.0) continue; // safety check

            a.die = d6; // inject die for this action
            a.fight(c);

            // Log deaths if they occurred this turn
            if (c.getHealth() <= 0.0) log.info("Creature {} died.", c.getName());
            if (a.getHealth() <= 0.0) log.info("Adventurer {} died.", a.getName());
            // IMPORTANT: no movement this turn if a fight occurred
        }

        // Moves (only those who did NOT have a live creature at START of the turn)
        for (Adventurer a : advAtStart) {
            if (hadLiveCreatureAtStart.contains(a)) continue; // fighters don't move this turn
            if (a.getHealth() <= 0.0) continue;

            Room r = currentRoomOf(a);
            if (r == null) r = startRoom.get(a);
            if (r == null) continue;

            List<Room> nbs = r.getNeighbors();
            if (!nbs.isEmpty()) {
                Room next = nbs.get(rand.nextInt(nbs.size()));
                r.removeAdventurer();
                next.place(a);
                a.loseHealth(MOVE_COST);
                if (a.getHealth() <= 0.0) log.info("Adventurer {} died.", a.getName());
            }
        }

        // Render snapshot (Polymorphia logs it; we just return it)
        StringBuilder sb = new StringBuilder();
        sb.append("Polymorphia MAZE: turn ").append(turnNumber).append("\n");
        for (Room r : rooms) sb.append(r).append("\n");
        return sb.toString().trim();
    }

    // Helpers to find specific actor’s room
    private Room currentRoomOf(Adventurer a) {
        for (Room r : rooms) if (r.getAdventurer() == a) return r;
        return null;
    }
    private Room currentRoomOf(Creature c) {
        for (Room r : rooms) if (r.getCreature() == c) return r;
        return null;
    }

    // Legacy helpers kept for earlier tests (exact names expected)
    private Room roomOfAdventurer() { // find room containing (single) adventurer (if any)
        for (Room r : rooms) if (r.getAdventurer() != null) return r;
        return null;
    }
    private Room roomOfCreature() { // find room containing (single) creature (if any)
        for (Room r : rooms) if (r.getCreature() != null) return r;
        return null;
    }

    // Accessors used by tests/utilities
    public List<Room> getRooms() { return rooms; }

    // Convenience: list names
    public List<String> roomNames() {
        return rooms.stream().map(Room::getName).collect(Collectors.toList());
    }

    /** Allow replacing the room list (e.g., switch layouts). */
    public void setRooms(List<Room> newRooms) {
        this.rooms = newRooms;
    }
}
