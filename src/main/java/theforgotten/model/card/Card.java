package theforgotten.model.card;

import theforgotten.model.fight.Fight;

public abstract class Card {

    private final String name;
    private final int cost;
    private final int power;
    private final int extra;
    private int usesPerFight;
    private String picture = "none";

    public Card(String name, int cost, int power, int extra) {
        this.name = name;
        this.cost = cost;
        this.power = power;
        this.extra = extra;
    }

    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public int getPower() {
        return power;
    }

    public int getExtra() {
        return extra;
    }

    public int getUsesPerFight() {
        return usesPerFight;
    }

    public void setUsesPerFight(int usesPerFight) {
        this.usesPerFight = usesPerFight;
    }

    public boolean isUnique() {
        return usesPerFight > 0;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public abstract void play(Fight fight);

    public abstract String describe();

    public abstract String getKind();

    @Override
    public String toString() {
        return name + " (" + getKind() + ", cost " + cost + ")";
    }
}
