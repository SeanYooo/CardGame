/**
    This class runs the card game. It holds both players, the deck, and the turn counter. 
    It builds the deck (either the default deck or one loaded from newCards.txt or seanCards.txt), deals cards, 
    handles each turn's attack or swap, applies type weaknesses and resistances, awards tokens, 
    checks for a winner, and prints the game summary at the end.

    @author Sean Michael S. Caguiwa
    @version November 23, 2026
*/

import java.util.*;
import java.io.*; // Used for File and FileNotFoundException when loading the deck file.

    public class GameMaster {
        private int turnCounter;
        private Player Player1;
        private Player Player2;
        private boolean hasWinner;
        private Random rando;
        private boolean randomDeal;
        private ArrayList<Card> deck;

        /**
         * The starting deck of 26 cards. The names and numbers were given to me.
         */
        private void assembleDeck()
        {
            deck.add( new Card( "Dragon", "Aquira", 174, 26 ) );
            deck.add( new Card( "Ghost", "Brawn", 130, 48 ) );
            deck.add( new Card( "Fairy", "Cerulea", 162, 29 ) );
            deck.add( new Card( "Dragon", "Demi", 147, 28 ) );
            deck.add( new Card( "Ghost", "Elba", 155, 37 ) );
            deck.add( new Card( "Fairy", "Fye", 159, 42 ) );
            deck.add( new Card( "Dragon", "Glyede", 129, 26 ) );
            deck.add( new Card( "Ghost", "Hydran", 163, 35 ) );
            deck.add( new Card( "Fairy", "Ivy", 146, 45 ) );
            deck.add( new Card( "Dragon", "Jet", 170, 24 ) );
            deck.add( new Card( "Ghost", "Kineti", 139, 21 ) );
            deck.add( new Card( "Fairy", "Levi", 160, 43 ) );
            deck.add( new Card( "Dragon", "Meadow", 134, 29 ) );
            deck.add( new Card( "Ghost", "Naidem", 165, 26 ) );
            deck.add( new Card( "Fairy", "Omi", 145, 21 ) );
            deck.add( new Card( "Dragon", "Puddles", 170, 34 ) );
            deck.add( new Card( "Ghost", "Quarrel", 151, 29 ) );
            deck.add( new Card( "Fairy", "Raven", 168, 32 ) );
            deck.add( new Card( "Dragon", "Surge", 128, 27 ) );
            deck.add( new Card( "Ghost", "Takiru", 140, 26 ) );
            deck.add( new Card( "Fairy", "Ustelia", 163, 47 ) );
            deck.add( new Card( "Dragon", "Verwyn", 145, 25 ) );
            deck.add( new Card( "Ghost", "Wyverin", 158, 32 ) );
            deck.add( new Card( "Fairy", "Xios", 155, 27 ) );
            deck.add( new Card( "Dragon", "Yora", 159, 44 ) );
            deck.add( new Card( "Ghost", "Zulu", 125, 46 ) );
        }

    /**
     * Loads cards from newCards.txt or seanCards.txt and it falls back to the default deck if it is missing.
    */
    private void assembleDeckFromFile() {
        deck.clear();
        // Basically this is Python's try/except, but in Java.
        try {
            File f = new File("newCards.txt");
            // If there is no newCards.txt, use my own deck, which adds the Human and God cards.
            if (!f.exists()) {
                f = new File("seanCards.txt");
            }
            Scanner in = new Scanner(f);

            while (in.hasNext()) {
                String type = in.next();
                String name = in.next();
                int hp = in.nextInt();
                int pwr = in.nextInt();

                if (type.equalsIgnoreCase("God")) {
                    // We only let god cards in, if the game uses random deal. We also let them in 25% of the time.
                    if (randomDeal && rando.nextDouble() <= 0.25) {
                        deck.add(new Card(type, name, hp, pwr));
                    }
                } else {
                    deck.add(new Card(type, name, hp, pwr));
                }
            }
            in.close();
        } 
        catch (FileNotFoundException e) {
            // Like Python's except: if newCards.txt or seanCards.txt isn't found, it will just fall
            // back to the default deck instead of crashing.
            System.out.println("Couldn't find newCards.txt or seanCards.txt, loading default deck.");
            assembleDeck();
        }
    }

        /**
         * Creates a GameMaster for the base game.
         * @param a player one
         * @param b player two
        */
        public GameMaster(Player a, Player b) {
            turnCounter = 1;
            Player1 = a;
            Player2 = b;
            deck = new ArrayList<Card>();
            rando = new Random();
            randomDeal = false;
            hasWinner = false;
            assembleDeck();
        }

        /**
         * Creates a GameMaster with options for random dealing and loading from a file.
         * @param a player one
         * @param b player two
         * @param isRandom whether to deal cards randomly
         * @param useFileDeck whether to load cards from newCards.txt or seanCards.txt
        */
        public GameMaster(Player a, Player b, boolean isRandom, boolean useFileDeck) {
            turnCounter = 1;
            Player1 = a;
            Player2 = b;
            deck = new ArrayList<Card>();
            rando = new Random();
            randomDeal = isRandom;
            hasWinner = false;

            if (useFileDeck) {
                assembleDeckFromFile();
            }
            else {
                assembleDeck();
            }
        }

        /**
         * Checks if a player has won the game.
         * @return true if there is a winner, false otherwise
        */
        public boolean hasWinner() {
            return hasWinner;
        }

        /**
         * Sets whether cards are dealt randomly instead of from the front of the deck.
        */
        public void setRandomDeal(boolean isRandom) {
            randomDeal = isRandom;
        }

        /**
         * This method checks if the defending card (type1) resists the attacking card (type2).
         * When a card resists an attack, it only takes half the normal damage.
        */
        public boolean checkResistance(String type1, String type2) {
            if (type1.equalsIgnoreCase("Dragon") && type2.equalsIgnoreCase("Ghost")) {
                return true;
            }
            else if (type1.equalsIgnoreCase("Ghost") && type2.equalsIgnoreCase("Fairy")) {
                return true;
            }
            else if (type1.equalsIgnoreCase("Fairy") && type2.equalsIgnoreCase("Dragon")) {
                return true;
            }
            // Gods resist everything, even other Gods, so they always take half damage
            else if (type1.equalsIgnoreCase("God")) {
                return true;
            }
            else {
                return false;
            }
        }

        /**
         * Checks if the defending card (type1) is weak to the attacking card (type2).
         * If it is weak, the attacker deals double damage.
        */
        public boolean checkWeakness(String type1, String type2) {
            if (type1.equalsIgnoreCase("Dragon") && type2.equalsIgnoreCase("Fairy")) {
                return true;
            }
            else if (type1.equalsIgnoreCase("Fairy") && type2.equalsIgnoreCase("Ghost")) {
                return true;
            }
            else if (type1.equalsIgnoreCase("Ghost") && type2.equalsIgnoreCase("Dragon")) {
                return true;
            }
            // Humans are weak to all our myth type cards (I just like to call it that way)
            else if (type1.equalsIgnoreCase("Human") &&
                    (type2.equalsIgnoreCase("Dragon") || type2.equalsIgnoreCase("Fairy") || type2.equalsIgnoreCase("Ghost"))) {
                return true;
            }
            // Base myth types are also weak to Humans (basically this is a glass cannon matchup)
            else if ((type1.equalsIgnoreCase("Dragon") || type1.equalsIgnoreCase("Fairy") || type1.equalsIgnoreCase("Ghost")) &&
                    type2.equalsIgnoreCase("Human")) {
                return true;
            }
            // Every non-God type is weak to Gods
            else if (!type1.equalsIgnoreCase("God") && type2.equalsIgnoreCase("God")) {
                return true;
            }
            else {
                return false;
            }
        }

        /**
         * This method deals damage from the attacking card to the target.
        */
        public String dealDamage(Card inPlay, Card target) {
            int damage = inPlay.getPower();
            String toPrint = "";
            if (checkResistance(target.getType(), inPlay.getType())) {
                damage = damage / 2;
                toPrint += String.format("      %s is resistant to %s.\n", target.getType(), inPlay.getType());
            }
            else if (checkWeakness(target.getType(), inPlay.getType())) {
                damage = damage * 2;
                toPrint += String.format("      %s is weak to %s.\n", target.getType(), inPlay.getType());
            }
            target.takeDamage(damage);
            toPrint += String.format("   %s deals %d damage on %s.\n", inPlay.getName(), damage, target.getName());
            toPrint += String.format("   %s has %d health left.\n", target.getName(), target.getHealth());
            return toPrint;
        }

        /**
         * We deal cards in this method.
         * If the our turncounter is odd, player 1 will get a card, otherwise player 2 will.
         * This also checks for "edge cases", that is, if a player's hand is full or the deck is empty.
        */
        public String dealCard() {
            Player toGetCard;
            if (turnCounter % 2 == 1) {
                toGetCard = Player1;
            }
            else {
                toGetCard = Player2;
            }
            
            if (toGetCard.handIsFull()) {
                return String.format("%s's hand is full.\n", toGetCard.getName());
            }
            else if (deck.isEmpty()) {
                return "The deck is empty.\n";
            }
            else {
                Card c;
                if (randomDeal && turnCounter <= 10) {
                    int randomIndex = rando.nextInt(deck.size());
                    // God cards make up 5/32 (or about 15.63%) of the deck in seanCards.txt.
                    // If a God card is picked first, there is a 70% chance we throw away that pick
                    // and roll a new random index from the deck.
                    if (deck.get(randomIndex).getType().equalsIgnoreCase("God") && rando.nextDouble() > 0.30) {
                        randomIndex = rando.nextInt(deck.size());
                    }
                    c = deck.remove(randomIndex);
                } 
                else {
                    c = deck.remove(0);
                }
                toGetCard.drawCard(c);
                turnCounter++;

                String result = String.format("%s draws %s.\n", toGetCard.getName(), c.getName());
                if (c.getType().equalsIgnoreCase("God")) {
                    result += "Congrats! You picked a God card!\n";
                }
                result += getVoiceLine(c);
                return result;
            }
        } 

        /**
         * Plays one turn using {@code action} which is either "swap" or "attack".
         * Knocking out a card gives the opponent a draw and gives the attacker a token.
        */
        public String play(String action) {
            String toPrint = "";
            Player playerToTurn;
            Player opponent;
            
            if (turnCounter % 2 == 1) {
                playerToTurn = Player1;
                opponent = Player2;
            }
            else {
                playerToTurn = Player2;
                opponent = Player1;
            }

            if (action.equalsIgnoreCase("swap")) {
                toPrint += String.format("   %s swaps out %s...\n",
                playerToTurn.getName(), playerToTurn.getActiveCard().getName());
                toPrint += playerToTurn.swap() + "\n";
            }
            else if (action.equalsIgnoreCase("attack")) {
                Card attacker = playerToTurn.getActiveCard();
                Card target = opponent.getActiveCard();

                toPrint += String.format("   %s attacks with %s.\n", playerToTurn.getName(), attacker.getName());
                // We play the attacker's voiceline before dealing damage.
                // This is just for the human card and the god cards, aside from them, it outputs nothing (blank).
                toPrint += getVoiceLine(attacker);
                toPrint += dealDamage(attacker, target);

                if (target.getHealth() <= 0) {
                    opponent.discard();
                    toPrint += String.format("   %s discards %s.\n", opponent.getName(), target.getName());

                    if (deck.isEmpty()) {
                        toPrint += "The deck is empty.\n";
                    }
                    else {
                        Card drawn;
                        if (deck.size() == 1) {
                            drawn = deck.remove(0);
                        }
                        // Compare health * power of the top two cards and give the higher product to the
                        // opponent whose card was discarded, returning the other card to the deck.
                        else {
                            Card first = deck.remove(0);
                            Card second = deck.remove(0);
                            int firstProduct = first.getHealth() * first.getPower();
                            int secondProduct = second.getHealth() * second.getPower();

                            if (firstProduct >= secondProduct) {
                                drawn = first;
                                deck.add(second);
                            }
                            else {
                                drawn = second;
                                deck.add(first);
                            }
                        }
                        opponent.drawCard(drawn);
                        toPrint += String.format("   %s draws %s.\n", opponent.getName(), drawn.getName());
                    }

                    // We reward our attacker with a token here, since the target's health is at zero (0).
                    playerToTurn.claimToken();
                    toPrint += String.format("   %s gets a token!\n", playerToTurn.getName());

                    // If this pushes their tokens to three (3), we declare our attacker as the winner.
                    if (playerToTurn.getTokens() == 3) {
                        hasWinner = true;
                        toPrint += String.format("%s wins!!!\n", playerToTurn.getName());
                    }
                }
            }
            turnCounter++;
            return toPrint;
        }

        /**
         * This method prints out the string that will be shown once a winner is declared.
         * Basically, this is a post-game report of the stats that transpired in the game.
        */
        public String gameReport() {
            String gR = "\n---=== GAME SUMMARY ===---\n";
            gR += "This game lasted " + (turnCounter - 1) + " turns.\n";
            gR += Player1.statusReport();
            gR += "\n";
            gR += Player2.statusReport();
            return gR;
        }

        /**
         * Returns a custom voiceline for special cards, that is, the human and god cards.
         * Returns an empty string for regular cards.
        */
        private String getVoiceLine(Card c) {
            String name = c.getName();

            // I rely on coffee to survive.
            if (name.equalsIgnoreCase("Sean")) {
                return "Sean: \"Man I need my coffee\"\n";
            }
            else if (name.equalsIgnoreCase("Linus_Torvalds")) {
                return "Linus_Torvalds: // Stands there *menacingly*\n";
            }
            else if (name.equalsIgnoreCase("Jensen_Huang")) {
                return "Jensen_Huang: \"I have the best linkedin ever.\"\n";
            }
            else if (name.equalsIgnoreCase("Alan_Turing")) {
                return "Alan_Turing: \"I'm deterministic.\"\n";
            }
            else if (name.equalsIgnoreCase("Tourist")) {
                return "Tourist: \"Oh that me? Pure aura.\"\n";
            }
            else if (name.equalsIgnoreCase("Sam_Altman")) {
                return "Sam_Altman: \"I will take your RAM.\"\n";
            }
            else {
                return "";
            }
        }
    }