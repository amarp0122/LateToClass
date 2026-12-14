# LateToClass

A New York City text adventure in Java. Your alarm didn't go off and you have to get to class at Pace before 9:00 AM. Pick how you get there (subway, Citi Bike or Uber) while keeping an eye on your time, money and energy. Random events like train delays and long elevator lines can make or break your morning.

## How to run

```
javac *.java
java LateToClass
```

## Files

- `LateToClass.java` – main file; starts the game, picks difficulty, play again
- `Game.java` – game loop, locations, choices and random events
- `Player.java` – tracks time, money and energy
- `Location.java` – a place in the game with a description and choices
