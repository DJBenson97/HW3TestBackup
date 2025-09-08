package polymorphia.characters;


import polymorphia.Room;

public class Adventurer extends Character {
    public Adventurer(String name) {
        super(name);
    }

    public void enterRoom(Room room) {
        if (getCurrentLocation() != null) {
            if (getCurrentLocation().equals(room)) {
                return;
            }
            getCurrentLocation().remove(this);
        }
        super.enterRoom(room);
    }

    public void doAction() {
        if (shouldFight()) {
            fight(getCurrentLocation().getRandomCreature());
        } else {
            move();
        }
    }

    Boolean shouldFight() {
        return creatureInRoomWithMe();
    }

    Boolean creatureInRoomWithMe() {
        return getCurrentLocation().hasLivingCreatures();
    }

    @Override
    public Boolean isAdventurer() {
        return true;
    }
}