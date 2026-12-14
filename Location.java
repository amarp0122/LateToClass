// Location.java
// A place in the game with a description and a list of choices.

public class Location {
    private String name;
    private String description;
    private String[] options;

    public Location(String name, String description, String[] options) {
        this.name = name;
        this.description = description;
        this.options = options;
    }

    public String getName() {
        return name;
    }

    public int getNumOptions() {
        return options.length;
    }

    public void show() {
        System.out.println("--- " + name + " ---");
        System.out.println(description);
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
    }
}
