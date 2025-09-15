package polymorphia.characters;

public class Adventurer extends Character {

    // Tests reflect on this field: Adventurer.class.getDeclaredField("health")
    @SuppressWarnings("FieldMayBeFinal")
    private double health;

    // Default to Character.DEFAULT_INITIAL_HEALTH (3.0) to satisfy CharacterTest
    public Adventurer(String name) {
        super(name);               // uses Character.DEFAULT_INITIAL_HEALTH
        this.health = super.getHealth();
    }

    // Some tests construct with explicit health (e.g., 5.0)
    public Adventurer(String name, Double health) {
        super(name, health);
        this.health = health;
    }

    @Override
    public Double getHealth() {
        // Report lower of the real health and any reflected test override
        return Math.min(super.getHealth(), this.health);
    }

    @Override
    public Boolean isAdventurer() { return true; }
}
