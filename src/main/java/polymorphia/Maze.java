package polymorphia;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;

import java.util.*;
import java.util.stream.Collectors;

public class Maze { // 2x2 room grid controller; handles placement, turns, and rules
    public static final double MOVE_COST  = 0.25;  // health lost when adventurer moves
    public static final double CLASH_COST = 0.5;   // health both lose after a fight turn

    private static final Logger log = LoggerFactory.getLogger(Maze.class);

    private final Random rand = new Random(); // RNG for random placement/movement choices

    // Default 2x2 layout
    private final Room nw = new Room("Northwest"); // top left
    private final Room ne = new Room("Northeast"); // top right
    private final Room sw = new Room("Southwest"); // bottom left
    private final Room se = new Room("Southeast"); // bottom right

    // fixed order for deterministic rendering (2x2 by default; replaced for 3x3 via factory)
    private List<Room> rooms = Arrays.asList(nw, ne, sw, se);

    // Legacy single actor fields (still used by HW2 style tests)
    private Adventurer adventurer; // single adventurer in maze (used by simple tests)
    private Creature creature;     // single creature in maze (used by simple tests)

    public Maze() { // wire up neighbors to form 2x2 grid
        nw.connect(ne); // top row
        nw.connect(sw); // left column
        ne.connect(se); // right column
        sw.connect(se); // bottom row
    }

    // 3x3 builder
    public static Maze build3x3() {
        Maze m = new Maze();
        // Rebuild rooms as 3x3; override rooms list and their connections
        Room nw = new Room("Northwest");
        Room n  = new Room("North");
        Room ne = new Room("Northeast");
        Room w  = new Room("West");
        Room c  = new Room("Center");
        Room e  = new Room("East");
        Room sw = new Room("Southwest");
        Room s  = new Room("South");
        Room se = new Room("Southeast");

        // horizontal connections
        nw.connect(n);  n.connect(ne);
        w.connect(c);   c.connect(e);
        sw.connect(s);  s.connect(se);

        // vertical connections
        nw.connect(w);  w.connect(sw);
        n.connect(c);   c.connect(s);
        ne.connect(e);  e.connect(se);

        m.rooms = Arrays.asList(nw, n, ne, w, c, e, sw, s, se);
        // clear out legacy single references for 3x3 games
        m.adventurer = null;
        m.creature = null;
        return m;
    }

    // Population (single)
    public void populate(Adventurer a, Creature c) { // set actors and randomly place them into rooms
        this.adventurer = a; // remember references so rules can query/adjust health (legacy)
        this.creature = c;   // remember references so rules can query/adjust health (legacy)
        randomFreeRoomForAdventurer().place(a); // ensure we don't overwrite another adventurer
        randomFreeRoomForCreature().place(c);   // ensure we don't overwrite another creature
    }

    // Population (lists)
    public void populate(List<Adventurer> adventurers, List<Creature> creatures) {
        // place all adventurers without overwriting each other
        for (Adventurer a : adventurers) {
            randomFreeRoomForAdventurer().place(a);
        }
        // place all creatures without overwriting each other
        for (Creature c : creatures) {
            randomFreeRoomForCreature().place(c);
        }
        // Clear legacy pointers; multi-roster games rely on scanning rooms
        this.adventurer = null;
        this.creature = null;
    }

    private Room randomFreeRoomForAdventurer() {
        // keep sampling until we find a room with an empty adventurer slot
        while (true) {
            Room r = rooms.get(rand.nextInt(rooms.size()));
            if (r.getAdventurer() == null) return r;
        }
    }

    private Room randomFreeRoomForCreature() {
        // keep sampling until we find a room with an empty creature slot
        while (true) {
            Room r = rooms.get(rand.nextInt(rooms.size()));
            if (r.getCreature() == null) return r;
        }
    }

    // Game over logic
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

    // Multi roster aware turn processing
    public String runTurnAndSnapshot(int turnNumber, Die d6) { // execute one turn and return printable state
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

            int ar = d6.roll();
            int cr = d6.roll();
            if (ar != cr) {
                int diff = Math.abs(ar - cr);
                if (ar > cr) setHealth(c, c.getHealth() - diff);
                else         setHealth(a, a.getHealth() - diff);
            }
            // clash cost for both
            setHealth(a, a.getHealth() - CLASH_COST);
            setHealth(c, c.getHealth() - CLASH_COST);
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
                setHealth(a, a.getHealth() - MOVE_COST);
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

    // Legacy helpers kept for HW2 style tests
    private Room roomOfAdventurer() { // find room containing (single) adventurer (if any)
        for (Room r : rooms) if (r.getAdventurer() != null) return r;
        return null;
    }
    private Room roomOfCreature() { // find room containing (single) creature (if any)
        for (Room r : rooms) if (r.getCreature() != null) return r;
        return null;
    }

    // mutate health via reflection since classes only expose getters (keeps Adventurer/Creature encapsulated)
    // Also log deaths when health crosses from >0 to <=0.
    private static void setHealth(Adventurer a, double newHealth) {
        try {
            double old = a.getHealth();
            var f = Adventurer.class.getDeclaredField("health"); // private field access
            f.setAccessible(true); // allow reflective write
            double clamped = Math.max(0.0, newHealth); // clamp at zero; no negative health
            f.setDouble(a, clamped);
            if (old > 0.0 && clamped <= 0.0) {
                log.info("Adventurer {} died.", a.getName());
            }
        } catch (ReflectiveOperationException ignored) {}
    }
    private static void setHealth(Creature c, double newHealth) {
        try {
            double old = c.getHealth();
            var f = Creature.class.getDeclaredField("health"); // private field access
            f.setAccessible(true); // allow reflective write
            double clamped = Math.max(0.0, newHealth); // clamp at zero; no negative health
            f.setDouble(c, clamped);
            if (old > 0.0 && clamped <= 0.0) {
                log.info("Creature {} died.", c.getName());
            }
        } catch (ReflectiveOperationException ignored) {} // safe to ignore
    }

    // Accessors used by tests/utilities
    public List<Room> getRooms() { return rooms; }

    // Convenience: list names
    public List<String> roomNames() {
        return rooms.stream().map(Room::getName).collect(Collectors.toList());
    }
}
