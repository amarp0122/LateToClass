// Game.java
// Runs the game: shows each location, reads the player's choice,
// and decides what happens next.

import java.util.Random;
import java.util.Scanner;

public class Game {
    // Each number stands for a place in the game
    private static final int APARTMENT = 0;
    private static final int STREET = 1;
    private static final int PLATFORM = 2;
    private static final int TRAIN = 3;
    private static final int DOWNTOWN = 4;
    private static final int LOBBY = 5;
    private static final int CLASSROOM = 6;   // reaching this ends the game

    private static final double UBER_COST = 35.00;

    private Player player;
    private Scanner in;
    private Random rand;
    private Location[] locations;
    private int current;

    public Game(Player player, Scanner in) {
        this.player = player;
        this.in = in;
        this.rand = new Random();
        this.locations = new Location[6];
        this.current = APARTMENT;
        buildLocations();
    }

    private void buildLocations() {
        locations[APARTMENT] = new Location("Your Apartment",
                "You wake up in a panic. Class at Pace starts at 9:00 AM.",
                new String[] {
                    "Throw on clothes and run out the door (3 min)",
                    "Take a quick shower (10 min, +energy)",
                    "Make breakfast (8 min, +energy)",
                    "Hit snooze... just a few more minutes"
                });

        locations[STREET] = new Location("Outside Your Building",
                "The street is loud and busy. How are you getting downtown?",
                new String[] {
                    "Walk to the subway station (5 min)",
                    "Grab a bacon, egg and cheese from the bodega ($6.50, 4 min, +energy)",
                    "Ride a Citi Bike all the way downtown ($5, about 25 min, -energy)",
                    "Call an Uber ($35, depends on traffic)"
                });

        locations[PLATFORM] = new Location("Subway Platform",
                "The platform is packed. You hear a train coming.",
                new String[] {
                    "Wait for the next train",
                    "Run down the stairs to catch the train that's pulling in (-energy)",
                    "Forget the subway and call an Uber ($35)"
                });

        locations[TRAIN] = new Location("On the Train",
                "You squeeze onto the train heading downtown.",
                new String[] {
                    "Ride it out (about 18 min)",
                    "Take a power nap (18 min, +energy)",
                    "Get off a few stops early and walk the rest (22 min, -energy)"
                });

        locations[DOWNTOWN] = new Location("Fulton Street",
                "You're downtown, a few blocks from One Pace Plaza.",
                new String[] {
                    "Sprint to Pace (3 min, -energy)",
                    "Walk at a normal pace (6 min)",
                    "Grab a coffee from the street cart ($2, 3 min, +energy)"
                });

        locations[LOBBY] = new Location("Pace Lobby",
                "You made it to Pace! Your classroom is upstairs and the elevator line is long.",
                new String[] {
                    "Wait for the elevator",
                    "Take the stairs (4 min, -energy)"
                });
    }

    public void play() {
        System.out.println("\nGood morning, " + player.getName() + "...");

        while (current != CLASSROOM) {
            System.out.println();
            player.showStatus();
            locations[current].show();
            int choice = getChoice(in, 1, locations[current].getNumOptions());
            System.out.println();

            switch (current) {
                case APARTMENT:
                    apartment(choice);
                    break;
                case STREET:
                    street(choice);
                    break;
                case PLATFORM:
                    platform(choice);
                    break;
                case TRAIN:
                    train(choice);
                    break;
                case DOWNTOWN:
                    downtown(choice);
                    break;
                case LOBBY:
                    lobby(choice);
                    break;
            }
        }

        ending();
    }

    private void apartment(int choice) {
        if (choice == 1) {
            System.out.println("You throw on yesterday's hoodie and run out the door.");
            player.useTime(3);
            current = STREET;
        } else if (choice == 2) {
            System.out.println("The hot water wakes you up. You feel human again.");
            player.useTime(10);
            player.changeEnergy(15);
        } else if (choice == 3) {
            System.out.println("You make eggs and toast. Way better than starving in class.");
            player.useTime(8);
            player.changeEnergy(25);
        } else {
            int lost = randomBetween(5, 15);
            System.out.println("You hit snooze and wake up " + lost + " minutes later. Big mistake.");
            player.useTime(lost);
            player.changeEnergy(10);
        }
    }

    private void street(int choice) {
        if (choice == 1) {
            System.out.println("You speed-walk to the subway station.");
            player.useTime(5);
            current = PLATFORM;
        } else if (choice == 2) {
            if (player.canAfford(6.50)) {
                System.out.println("The bodega guy makes your sandwich fast. Worth it.");
                player.spend(6.50);
                player.useTime(4);
                player.changeEnergy(20);
            } else {
                System.out.println("You don't have enough money for that.");
            }
        } else if (choice == 3) {
            if (!player.canAfford(5.00)) {
                System.out.println("You don't have enough money for a bike.");
            } else if (player.getEnergy() < 20) {
                System.out.println("You're way too tired to bike all the way downtown.");
            } else {
                int ride = randomBetween(22, 30);
                System.out.println("You grab a Citi Bike and pedal downtown. The ride takes " + ride + " minutes.");
                player.spend(5.00);
                player.useTime(ride);
                player.changeEnergy(-20);
                current = DOWNTOWN;
            }
        } else {
            takeUber(20, 40);
        }
    }

    private void platform(int choice) {
        if (choice == 1) {
            int wait = randomBetween(2, 8);
            System.out.println("You wait on the platform for " + wait + " minutes.");
            player.useTime(wait);
            // 25% chance of a delay
            if (rand.nextInt(100) < 25) {
                int delay = randomBetween(5, 10);
                System.out.println("Announcement: trains are delayed. You wait another " + delay + " minutes.");
                player.useTime(delay);
            }
            System.out.println("Finally, the train pulls in.");
            current = TRAIN;
        } else if (choice == 2) {
            if (player.getEnergy() < 10) {
                System.out.println("You're too tired to run. Better just wait.");
                return;
            }
            player.changeEnergy(-10);
            // 50/50 chance you make it
            if (rand.nextBoolean()) {
                System.out.println("You fly down the stairs and slip through the doors just in time!");
                current = TRAIN;
            } else {
                System.out.println("The doors close right in your face. Classic.");
                player.useTime(1);
            }
        } else {
            takeUber(18, 35);
        }
    }

    private void train(int choice) {
        if (choice == 1) {
            int ride = 18;
            System.out.println("You grab a pole and ride it out.");
            // 30% chance the train gets stuck
            if (rand.nextInt(100) < 30) {
                int held = randomBetween(5, 12);
                System.out.println("The train stops between stations because of traffic ahead. You're stuck for " + held + " minutes.");
                ride += held;
            }
            player.useTime(ride);
            System.out.println("You get off at Fulton Street.");
        } else if (choice == 2) {
            System.out.println("You close your eyes for a quick power nap.");
            player.useTime(18);
            player.changeEnergy(15);
            // 25% chance you miss your stop
            if (rand.nextInt(100) < 25) {
                System.out.println("You wake up two stops too far! You have to ride back (8 min).");
                player.useTime(8);
            } else {
                System.out.println("You wake up right at Fulton Street.");
            }
        } else {
            System.out.println("You get off early and walk the rest of the way downtown.");
            player.useTime(22);
            player.changeEnergy(-10);
        }
        current = DOWNTOWN;
    }

    private void downtown(int choice) {
        if (choice == 1) {
            if (player.getEnergy() >= 25) {
                System.out.println("You sprint past the tourists and make it to Pace in 3 minutes.");
                player.useTime(3);
                player.changeEnergy(-25);
            } else {
                System.out.println("You try to sprint but you're out of gas. You end up walking slowly.");
                player.useTime(7);
            }
            current = LOBBY;
        } else if (choice == 2) {
            System.out.println("You walk to Pace at a normal pace.");
            player.useTime(6);
            current = LOBBY;
        } else {
            if (player.canAfford(2.00)) {
                System.out.println("You grab a hot coffee from the cart. Energy boost!");
                player.spend(2.00);
                player.useTime(3);
                player.changeEnergy(15);
            } else {
                System.out.println("You don't even have $2. No coffee for you.");
            }
        }
    }

    private void lobby(int choice) {
        if (choice == 1) {
            int wait = randomBetween(1, 10);
            System.out.println("You wait " + wait + " minutes for the elevator and ride up.");
            player.useTime(wait);
        } else {
            if (player.getEnergy() >= 15) {
                System.out.println("You take the stairs two at a time.");
                player.useTime(4);
                player.changeEnergy(-15);
            } else {
                System.out.println("You keep stopping to catch your breath on the stairs.");
                player.useTime(7);
            }
        }
        current = CLASSROOM;
    }

    private void takeUber(int minRide, int maxRide) {
        if (!player.canAfford(UBER_COST)) {
            System.out.println("You check your balance. You can't afford an Uber right now.");
            return;
        }
        int ride = randomBetween(minRide, maxRide);
        System.out.println("You call an Uber for $" + String.format("%.2f", UBER_COST) + ".");
        if (ride > 30) {
            System.out.println("Traffic is terrible. The ride takes " + ride + " minutes.");
        } else {
            System.out.println("Traffic isn't bad. The ride takes " + ride + " minutes.");
        }
        player.spend(UBER_COST);
        player.useTime(ride);
        current = DOWNTOWN;
    }

    private void ending() {
        int left = player.getMinutesLeft();
        System.out.println("\n==================================");
        System.out.println("You walk into class at " + player.getClockTime() + ".");
        if (left >= 0) {
            System.out.println("You slide into your seat with " + left + " minute(s) to spare. YOU WIN!");
        } else if (left >= -5) {
            System.out.println("You're " + (-left) + " minute(s) late. The professor gives you a look, but you're marked present.");
        } else {
            System.out.println("You're " + (-left) + " minutes late. You've been marked absent. GAME OVER.");
        }
        System.out.println("Money left: $" + String.format("%.2f", player.getMoney())
                + " | Energy left: " + player.getEnergy() + "/100");
        System.out.println("==================================");
    }

    // Returns a random number from min to max (including both)
    private int randomBetween(int min, int max) {
        return rand.nextInt(max - min + 1) + min;
    }

    // Keeps asking until the user types a whole number from min to max
    public static int getChoice(Scanner in, int min, int max) {
        while (true) {
            System.out.print("Enter a choice (" + min + "-" + max + "): ");
            String line = in.nextLine().trim();
            try {
                int choice = Integer.parseInt(line);
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException e) {
                // not a number, so we fall through to the error message
            }
            System.out.println("Invalid input. Please enter a number from " + min + " to " + max + ".");
        }
    }
}
