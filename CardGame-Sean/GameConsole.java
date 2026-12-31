/**
    This class runs the console version of the card game. It takes the two player names from the command line, 
    asks whether to turn on random deal and the custom deck, then deals the starting hands. 
    After that it keeps asking each player to attack or swap until someone wins, 
    and prints the game summary at the end.

    @author Sean Michael S. Caguiwa
    @version November 23, 2026
*/

import java.util.*;

public class GameConsole {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        Player p1 = new Player(args[0]);
        Player p2 = new Player(args[1]);

        // We prompt them to ask whether or not they want to enable random deals.
        System.out.print("Enable random deal (y/n)? ");
        String randomChoice = in.nextLine().trim(); // trim is just a force of habit, I do this even in python
        boolean isRandom = randomChoice.equalsIgnoreCase("y");

        // We now prompt them whether or not they want to get new cards from a file.
        System.out.println();
        System.out.print("Load deck from file (y/n)? ");
        String fileChoice = in.nextLine().trim();
        boolean useFileDeck = fileChoice.equalsIgnoreCase("y");

        GameMaster gm = new GameMaster(p1, p2, isRandom, useFileDeck);
        System.out.println();
        System.out.printf("Welcome, %s and %s!\n", p1.getName(),  p2.getName());
        System.out.println("The game begins.");

        while (!p1.handIsFull() || !p2.handIsFull()) {
            System.out.println();
            System.out.print(gm.dealCard());
        } 

        // Play until someone has 3 tokens
        while (!gm.hasWinner()) {
            System.out.println();
            System.out.print("Attack or Swap? ");
            String action = in.nextLine();
            System.out.print(gm.play(action));
        }
        System.out.print(gm.gameReport());
        in.close();
    }
}