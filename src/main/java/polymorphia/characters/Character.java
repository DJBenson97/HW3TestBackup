package polymorphia.characters;

import polymorphia.Die;
import polymorphia.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Character {
    static final Double DEFAULT_INITIAL_HEALTH = 3.0;
    static final Double HEALTH_LOST_IN_FIGHT_REGARDLESS_OF_OUTCOME = 0.5;
    static final Double HEALTH_LOST_IN_MOVING_ROOMS = 0.25;

    protected String name;
    private Double health;

    Die die = Die.sixSided();
    private Room currentLocation;

    private static final Logger log = LoggerFactory.getLogger(Character.class);

    public Room getCurrentLocation() {
        return currentLocation;
    }

    public Character(String name) {
        this(name, DEFAULT_INITIAL_HEALTH);
    }

    public Character(String name, Double initialHealth) {
        this.name = name;
        this.health = initialHealth;
    }

    public void enterRoom(Room room) {
        this.currentLocation = room;
    }

    @Override
    public String toString() {
        return getName() + "(health: " + getHealth() + ")";
    }

    public void loseHealth(Double healthPoints) {
        if (health <= 0) {
            return;     // already dead
        }
        health -= healthPoints;

        if (health <= 0) {
            log.info("{} just died!", name);   // logging instead of println
            health = 0.0;                      // clamp to 0 for stable assertions
        }
    }

    public Double getHealth() { return health; }
    public String getName() { return name; }
    public Boolean isAlive() { return getHealth() > 0; }
    public void loseFightDamage(double fightDamage) { loseHealth(fightDamage); }
    public Boolean isAdventurer() { return false; }
    public Boolean isCreature() { return false; }

    public void fight(Character opponent) {
        Integer myRoll = die.roll();
        Integer theirRoll = die.roll();

        log.info("{} is fighting {}", getName(), opponent.getName());
        log.debug("{} rolled {}", getName(), myRoll);
        log.debug("{} rolled {}", opponent.getName(), theirRoll);

        if (myRoll > theirRoll) {
            opponent.loseFightDamage(myRoll - theirRoll);
        } else if (theirRoll > myRoll) {
            loseFightDamage(theirRoll - myRoll);
        }

        loseHealth(HEALTH_LOST_IN_FIGHT_REGARDLESS_OF_OUTCOME);
        opponent.loseHealth(HEALTH_LOST_IN_FIGHT_REGARDLESS_OF_OUTCOME);
    }

    public void doAction() {
        // Only live adventurers take turns (creatures don't act)
        if (!isAlive()) return;

        Room here = getCurrentLocation();
        if (here == null) return;

        if (isAdventurer()) {
            // If a live creature is here, fight; otherwise move
            Creature c = here.getCreature();
            boolean creatureAlive = (c != null && c.getHealth() > 0.0);
            if (creatureAlive) {
                fight(c);
            } else {
                move(); // costs 0.25 health
            }
        }
    }

    protected void move() {
        Room from = getCurrentLocation();
        Room nextLocation = from.getRandomNeighbor();
        log.debug("{} moved from {} to {}", getName(), from.getName(), nextLocation.getName());
        nextLocation.enter(this);
        loseHealth(HEALTH_LOST_IN_MOVING_ROOMS);
    }
}