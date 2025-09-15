package polymorphia;

import java.util.Random;

public class Die {
    private final Random rand;
    private final int sides;

    public Die(int sides) {
        this.rand = new Random();
        this.sides = sides;
    }

    public int roll() {
        return rand.nextInt(sides) + 1;
    }

    // Needed by Character.java (factory for a d6)
    public static Die sixSided() {
        return new Die(6);
    }
}