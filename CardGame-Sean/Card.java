/**
    This class represents one card in the game. Each card has a type, name, health, and attack power. 
    It also has methods to get these values and reduce its health when attacked.

    @author Sean Michael S. Caguiwa
    @version November 23, 2026
*/

public class Card {
    private String type;
    private String name;
    private int health;
    private int attackPower;

    public Card(String t, String n, int h, int p) {
        type = t;
        name = n;
        health = h;
        attackPower = p;
    }

    
    /**
     * @return the name of the card.
    */
    public String getName() {
        return name;
    }

    /**
     * @return the type of the card.
    */
    public String getType() {
        return type;
    }

    /**
     * @return the amount of health of the card.
    */
    public int getHealth() {
        return health;
    }

    /**
     * @return the power level of the card.
    */
    public int getPower() {
        return attackPower;
    }

    /**
     * takes damage
    */
    public void takeDamage(int d) {
        health -= d;
    }
}