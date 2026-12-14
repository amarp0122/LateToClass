// LateToClass.java
// Main file. Run this one to play the game.

import java.util.Scanner;

public class LateToClass {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("          LATE TO CLASS");
        System.out.println("  A New York City text adventure");
        System.out.println("==================================");
        System.out.println("Your alarm didn't go off. Get to class at Pace before 9:00 AM!");
        System.out.println("Watch your time, money, and energy.\n");

        System.out.print("What's your name? ");
        String name = in.nextLine().trim();
        if (name.isEmpty()) {
            name = "Student";
        }

        int[] startingMinutes = {50, 40, 30};
        boolean playAgain = true;

        while (playAgain) {
            System.out.println("\nPick a difficulty:");
            System.out.println("1. Easy   (50 minutes until class)");
            System.out.println("2. Normal (40 minutes until class)");
            System.out.println("3. Hard   (30 minutes until class)");
            int level = Game.getChoice(in, 1, 3);

            Player player = new Player(name, startingMinutes[level - 1], 40.00);
            Game game = new Game(player, in);
            game.play();

            System.out.println("\nPlay again?");
            System.out.println("1. Yes");
            System.out.println("2. No");
            playAgain = Game.getChoice(in, 1, 2) == 1;
        }

        System.out.println("Thanks for playing Late to Class!");
        in.close();
    }
}
