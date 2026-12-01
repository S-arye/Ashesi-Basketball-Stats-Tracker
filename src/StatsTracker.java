import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
public class StatsTracker {
    private List<Player> players;
    private List<Team> teams;
    private List<Game> games;

    private Map<String, List<PlayerStats>> gameStats;

    public StatsTracker(){
        players = new ArrayList<>();
        teams = new ArrayList<>();
        games = new ArrayList<>();
        gameStats = new HashMap<>();
    }

public void addPlayer(Player player){
    if(player == null){
        throw new IllegalArgumentException("Player cannot be null.");
    }
    if(players.contains(player)){
        throw new IllegalArgumentException("Player already exists.");
    }

    players.add(player);
}
public List<Player> getPlayers() {
    return new ArrayList<>(players);
}

public Player findPlayerByName(String name){
    for(Player player:players){
        if(player.getName() != null && player.getName().equalsIgnoreCase(name)){
            return player;
        }

        }
        return null;
    }
public void addTeam(Team team) {
    if (team == null) {
        throw new IllegalArgumentException("Team cannot be null.");
    }

    if (teams.contains(team)) {
        throw new IllegalArgumentException("Team already exists.");
    }

    teams.add(team);
}
public List<Team> getTeams() {
    return new ArrayList<>(teams);
}

public Game findGameById(String gameId) {
    for (Game game : games) {
        if (game.getGameId().equals(gameId)) {
            return game;
        }
    }
    return null;
}
public void addGame(Game game) {
    if (game == null) {
        throw new IllegalArgumentException("Game cannot be null.");
    }

    if (findGameById(game.getGameId()) != null) {
        throw new IllegalArgumentException("Game ID already exists.");
    }

    games.add(game);
    gameStats.put(game.getGameId(), new ArrayList<>());
}
}

