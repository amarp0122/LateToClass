// Player.java
// Keeps track of the player's time, money, and energy.

public class Player {
    private String name;
    private int minutesLeft;   // minutes until class starts (negative = late)
    private double money;
    private int energy;        // 0 to 100

    public Player(String name, int minutesLeft, double money) {
        this.name = name;
        this.minutesLeft = minutesLeft;
        this.money = money;
        this.energy = 50;
    }

    public String getName() {
        return name;
    }

    public int getMinutesLeft() {
        return minutesLeft;
    }

    public double getMoney() {
        return money;
    }

    public int getEnergy() {
        return energy;
    }

    public void useTime(int minutes) {
        minutesLeft -= minutes;
    }

    public boolean canAfford(double cost) {
        return money >= cost;
    }

    public void spend(double cost) {
        money -= cost;
    }

    // Energy always stays between 0 and 100
    public void changeEnergy(int amount) {
        energy += amount;
        if (energy > 100) {
            energy = 100;
        }
        if (energy < 0) {
            energy = 0;
        }
    }

    // Class starts at 9:00 AM, so work backwards from that
    public String getClockTime() {
        int totalMinutes = 9 * 60 - minutesLeft;
        int hour = totalMinutes / 60;
        int minute = totalMinutes % 60;
        return String.format("%d:%02d AM", hour, minute);
    }

    public void showStatus() {
        String timeText;
        if (minutesLeft >= 0) {
            timeText = minutesLeft + " min until class";
        } else {
            timeText = (-minutesLeft) + " min LATE";
        }
        System.out.println("[" + getClockTime() + "] " + timeText
                + " | Money: $" + String.format("%.2f", money)
                + " | Energy: " + energy + "/100");
    }
}
