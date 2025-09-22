package polymorphia.characters;

import polymorphia.Die;
import polymorphia.Room;

/**
 * Test-compatible Character base class (concrete).
 * Implements movement, fighting, and legacy API the tests call.
 */
public class Character {
    // Legacy constants referenced by tests
    public static final double HEALTH_LOST_IN_FIGHT_REGARDLESS_OF_OUTCOME = 0.5;
    public static final double HEALTH_LOST_IN_MOVING_ROOMS = 0.25;
    public static final double DEFAULT_INITIAL_HEALTH = 3.0;

    // Tests expect a public field named 'die' they can set
    public Die die;

    private final String name;
    private double health;
    private Room currentLocation;

    // ---- ctors (boxed Double to match Adventurer/Creature style)
    public Character(String name) { this(name, DEFAULT_INITIAL_HEALTH); }
    public Character(String name, Double health) {
        this.name   = name;
        this.health = clamp(health == null ? DEFAULT_INITIAL_HEALTH : health.doubleValue());
    }

    // ---- accessors (boxed Double to match subclasses)
    public String getName() { return name; }
    public Double getHealth() { return health; }

    public boolean isDead()  { return health <= 0.0; }
    public boolean isAlive() { return !isDead(); }

    // ---- room/location API used by tests
    public void enterRoom(Room r) { this.currentLocation = r; }
    public Room getCurrentLocation() { return currentLocation; }

    // ---- health mutation used by tests
    public void loseHealth(double amount) {
        if (amount <= 0) return;
        setHealth(health - amount);
    }
    public void setHealth(double value) { this.health = clamp(value); }
    private static double clamp(double v) { return v < 0.0 ? 0.0 : v; }

    // ---- identity hooks; subclasses override these
    public Boolean isAdventurer() { return false; }
    public Boolean isCreature()   { return false; }

    // ---- behavior expected by CharacterTest

    /** One turn of behavior:
     *  Adventurers: if a live creature shares the room, fight; else move and pay 0.25.
     *  Creatures: no-op (per assignment, only adventurers take turns).
     */
    public void doAction() {
        if (!Boolean.TRUE.equals(isAdventurer())) return;        // creatures don't act
        if (currentLocation == null || !isAlive()) return;

        var c = currentLocation.getCreature();
        boolean creatureAliveHere = c != null && c.getHealth() > 0.0;

        if (creatureAliveHere) {
            fight(c);
            return; // no movement on a fight turn
        }

        // Move to a random neighbor and pay movement cost
        Room next = currentLocation.getRandomNeighbor();
        if (next != null && next != currentLocation) {
            currentLocation.removeAdventurer();
            next.enter(this); // Room.enter(Character) sets the right slot
            loseHealth(HEALTH_LOST_IN_MOVING_ROOMS);
        }
    }

    /** Fight a creature in the same room:
     *  - if die is present, both roll and loser loses the difference
     *  - regardless of rolls or die presence, both lose 0.5
     *  - no movement this turn (handled by caller/doAction)
     */
    public void fight(Creature opponent) {
        if (opponent == null || !isAlive() || opponent.getHealth() <= 0.0) return;

        // If a die is present, compute roll difference damage
        if (die != null) {
            int aRoll = die.roll();
            int cRoll = die.roll();
            if (aRoll != cRoll) {
                int diff = Math.abs(aRoll - cRoll);
                if (aRoll > cRoll) {
                    opponent.loseHealth(diff);
                } else {
                    loseHealth(diff);
                }
            }
        }

        // Regardless of outcome (or lack of die), both lose 0.5
        loseHealth(HEALTH_LOST_IN_FIGHT_REGARDLESS_OF_OUTCOME);
        opponent.loseHealth(HEALTH_LOST_IN_FIGHT_REGARDLESS_OF_OUTCOME);
    }

    // Pretty form used by testToString()
    @Override
    public String toString() {
        String kind = Boolean.TRUE.equals(isAdventurer()) ? "Adventurer"
                    : Boolean.TRUE.equals(isCreature())   ? "Creature"
                    : "Character";
        return kind + " " + name + "(health: " + format(getHealth()) + ")";
    }

    private static String format(Double h) {
        if (h == null) return "0";
        double v = h.doubleValue();
        double r = Math.rint(v);
        return Math.abs(v - r) < 1e-9 ? String.valueOf((int) r) : String.valueOf(v);
    }
}
