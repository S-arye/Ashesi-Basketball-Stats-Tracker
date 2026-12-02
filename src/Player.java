public class Player {

    private String name;
    private int jerseyNumber;
    private String position;

    public Player() {

    }

    public Player(String name, int jerseyNumber, String position) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty.");
        }

        if (jerseyNumber < 0 || jerseyNumber > 99) {
            throw new IllegalArgumentException(
                "Jersey number must be between 0 and 99."
            );
        }

        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Position cannot be empty.");
        }

        this.name = name.trim();
        this.jerseyNumber = jerseyNumber;
        this.position = position.trim();
    }

    public String getName() {
        return name;
    }

    public int getJerseyNumber() {
        return jerseyNumber;
    }

    public String getPosition() {
        return position;
    }

    @Override
    public String toString() {
        return "#" + jerseyNumber + " - " + name;
    }
}