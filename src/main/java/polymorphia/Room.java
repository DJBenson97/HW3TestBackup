package polymorphia;

import polymorphia.characters.Adventurer;
import polymorphia.characters.Creature;
import polymorphia.characters.Character;

import java.util.ArrayList;
import java.util.List;

public class Room { // represents single room in the maze
    private final String name; // name of the room (e.g., "Northwest")
    private final List<Room> neighbors = new ArrayList<>(); // directly connected rooms
    private Adventurer adventurer; // adventurer currently in room (at most one)
    private Creature creature;     // creature currently in room (at most one)

    public Room(String name) { // constructor: set room's name
        this.name = name;
    }

    public String getName() { // return room name
        return name;
    }

    // connect room to another (bidirectional)
    public void connect(Room other) {
        if (other == null || other == this) return; // ignore null or self connect
        if (!neighbors.contains(other)) { // only add if not already connected
            neighbors.add(other);        // add to room's neighbors
            other.neighbors.add(this);   // add room to the other's neighbors
        }
    }

    // alias some tests use
    public void addNeighbor(Room neighbor) {
        connect(neighbor);
    }

    public List<Room> getNeighbors() { // return all neighboring rooms
        return neighbors;
    }

    public void place(Adventurer a) { this.adventurer = a; } // put adventurer here
    public void place(Creature c)   { this.creature = c;  } // put creature here

    public Adventurer getAdventurer() { return adventurer; } // get adventurer (null if none)
    public Creature getCreature()     { return creature;   } // get creature (null if none)

    public void removeAdventurer() { this.adventurer = null; } // remove adventurer from room

    public boolean hasBothAlive() { // true if both adventurer and creature are present and alive
        return adventurer != null && creature != null
                && adventurer.getHealth() > 0.0
                && creature.getHealth() > 0.0;
    }

    public boolean hasAdventurerOnlyAlive() { // true if adventurer is present and alive, but no living creature
        return adventurer != null
                && adventurer.getHealth() > 0.0
                && (creature == null || creature.getHealth() <= 0.0);
    }

    @Override
    public String toString() { // return string representation of room contents
        StringBuilder sb = new StringBuilder(name).append(":\n");
        if (adventurer != null) { // print adventurer if present
            sb.append("Adventurer ").append(adventurer.getName())
              .append("(health: ").append(format(adventurer.getHealth())).append(") is here\n");
        }
        if (creature != null) { // print creature if present
            sb.append("Creature ").append(creature.getName())
              .append("(health: ").append(format(creature.getHealth())).append(") is here\n");
        }
        return sb.toString().trim(); // trim trailing newline
    }

    private static String format(double h) { // helper: format health nicely
        double rounded = Math.rint(h); // round to nearest integer
        return Math.abs(h - rounded) < 1e-9
                ? String.valueOf((int) rounded) // print as int if very close
                : String.valueOf(h);            // else print as double
    }

    // helpers used by Character.java

    // Pick a random neighboring room (fallback to self if none)
    public Room getRandomNeighbor() {
        if (neighbors.isEmpty()) return this;
        int i = (int) (Math.random() * neighbors.size());
        return neighbors.get(i);
    }

    // Allow any Character to enter this room (keeps 1A/1C model)
    public void enter(Character who) {
        if (who == null) return;
        who.enterRoom(this); // updates Character.currentLocation
        if (who.isAdventurer()) {
            this.adventurer = (Adventurer) who;
        } else if (who.isCreature()) {
            this.creature = (Creature) who;
        }
    }
}