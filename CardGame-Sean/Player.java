/**
    This class represents a player in the card game. 
    A player has a name, a token counter, and a hand of up to 5 cards, where the card at index 0 is the active card.
    It lets the player draw, discard, and swap cards, claim tokens, and print a status report of their hand.

    @author Sean Michael S. Caguiwa
    @version November 23, 2026
*/

public class Player {
    private String name;
    private int tokenCounter;
    private Card[] cardObjects;   // index 0 is the active card
    private boolean fullHand;

    public Player(String n) {
        name = n;
        tokenCounter = 0;
        cardObjects = new Card[5];
        fullHand = false;
    }

    /**
     * The draw card method draws a card from the deck.
    */
    public void drawCard(Card c) {
        for (int i = 0; i < cardObjects.length; i++) {
            if (cardObjects[i] == null) {
                cardObjects[i] = c;

                // length - 1 in case the hand size changes. Since it's fixed at 5, it is possible to use just 4.
                if (i == cardObjects.length - 1) {
                    fullHand = true;
                }
                return;
            }
        }
    }

    /**
     * We use this method to discard our card.
    */
    public void discard() {
        // Shift everything left so the next card becomes active.
        for (int i = 0; i < cardObjects.length - 1; i++) {
            cardObjects[i] = cardObjects[i + 1];
        }
        cardObjects[cardObjects.length - 1] = null;
        fullHand = false;
    }

    /**
     * In this method, we allow the player to swap his active card with another card. If he has nothing to swap with, it returns.
    */
    public String swap() {
        // Cards are packed to the left, so an empty slot 0 or 1 means there's nothing to swap.
        if (cardObjects[0] == null || cardObjects[1] == null) {
            return name + " has no other card to swap with. Turn forfeited.";
        }

        int targetIndex = findCard();
        if (targetIndex == -1) {
            return name + " has no other card to swap with. Turn forfeited.";
        }

        Card temp = cardObjects[0];
        cardObjects[0] = cardObjects[targetIndex];
        cardObjects[targetIndex] = temp;

        return String.format("   %s is now active with %d health.", cardObjects[0].getName(), cardObjects[0].getHealth());
    }

    /**
     * We just find the inactive card with the highest health * power.
     * It returns its index, or -1 if there isn't one.
    */
    private int findCard() {
        int bestIndex = -1;
        int highestProduct = -1;

        for (int i = 1; i < cardObjects.length; i++) {
            if (cardObjects[i] != null) {
                int product = cardObjects[i].getHealth() * cardObjects[i].getPower();
                if (product > highestProduct) {
                    highestProduct = product;
                    bestIndex = i;
                }
            }
        }

        return bestIndex;
    }

    /**
     * This method increments our tokenCounter.
    */
    public void claimToken() {
        tokenCounter++;
    }

    /**
     * This method returns the active card, that is, the card at index 0.
    */
    public Card getActiveCard() {
        return cardObjects[0];
    }

    /**
     * Returns the array of cards in hand (including empty slots as null).
     */
    public Card[] getCards() {
        return cardObjects;
    }

    /**
     * This method returns the name of our player.
    */
    public String getName() {
        return name;
    }

    /**
     * This method returns the number of tokens, this is for tracking purposes.
    */
    public int getTokens() {
        return tokenCounter;
    }

    /**
     * In this method, we check if our player's hand is full.
    */
    public boolean handIsFull() {
        return fullHand;
    }

    /**
     * We get a report of the player's card status.
    */
    public String statusReport() {
        String report = name.toUpperCase() + "\n";

        for (int i = 0; i < cardObjects.length; i++) {
            if (cardObjects[i] != null) {
                report += String.format("%11s : %3d\n", cardObjects[i].getName(), cardObjects[i].getHealth());
            }
        }
        return report;
    }
}