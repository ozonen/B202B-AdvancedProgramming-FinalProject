package theforgotten.model.fight;

public abstract class Fighter {

    private final String name;
    private final int maxHp;
    private int hp;
    private int block;

    public Fighter(String name, int maxHp) {
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public void takeHit(int damage) {
        int blocked = Math.min(block, damage);
        block -= blocked;
        loseHp(damage - blocked);
    }

    public void loseHp(int amount) {
        hp = Math.max(0, hp - amount);
    }

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public void addBlock(int amount) {
        block += amount;
    }

    public void clearBlock() {
        block = 0;
    }

    public boolean isDead() {
        return hp == 0;
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getBlock() {
        return block;
    }

    @Override
    public String toString() {
        return name + " " + hp + "/" + maxHp;
    }
}
