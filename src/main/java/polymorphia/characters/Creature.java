package polymorphia.characters;

public class Creature extends Character {

    public Creature(String name) {
        super(name);
    }

    @Override
    public Boolean isCreature() {
        return true;
    }

}
