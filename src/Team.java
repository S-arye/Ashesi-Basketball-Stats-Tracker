import java.util.ArrayList;

// This class represents a basketball team: a name and a roster of players.

public class Team {

    private String teamName;
    private ArrayList<Player> players;

    // Constructor – creates a team with an empty roster
    public Team(String teamName) {
        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException("Team name cannot be empty.");
        }
        this.teamName = teamName.trim();
        this.players = new ArrayList<>();
    }


    public String getTeamName() {
        return teamName;
    }

    // Adds a player to the roster. A player can't be added twice, and two
    // players on the same team can't wear the same jersey number.
    public void addPlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null.");
        }
        if (players.contains(player)) {
            throw new IllegalArgumentException(player.getName() + " is already on " + teamName + ".");
        }
        for (Player p : players) {
            if (p.getJerseyNumber() == player.getJerseyNumber()) {
                throw new IllegalArgumentException("Jersey #" + player.getJerseyNumber()
                        + " is already taken on " + teamName + " by " + p.getName() + ".");
            }
        }
        players.add(player);
    }

    // Returns a copy of the roster, so outside code can't change it directly
    public ArrayList<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    // Returns true if the given player is on this team
    public boolean hasPlayer(Player player) {
        return players.contains(player);
    }


    @Override
    public String toString() {
        return teamName;
    }
}

