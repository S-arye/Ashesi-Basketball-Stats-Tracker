import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class StatsTracker {
    private List<Player> players;
    private List<Team> teams;
    private List<Game> games;

    private Map<String, List<PlayerStats>> gameStats;

    public StatsTracker() {

    DatabaseManager.initializeDatabase();

    teams = DatabaseManager.loadTeams();

    players = DatabaseManager.loadPlayers(teams);

    games = DatabaseManager.loadGames(teams);

    gameStats = DatabaseManager.loadGameStats(
        teams, games
    );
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

public void registerPlayer(Player player, Team team) {

    if (player == null || team == null) {
        throw new IllegalArgumentException(
            "Player and team are required."
        );
    }

    if (!teams.contains(team)) {
        throw new IllegalArgumentException(
            "Team is not registered."
        );
    }

    if (players.contains(player)) {
        throw new IllegalArgumentException(
            "Player already exists."
        );
    }

    for (Player existing : team.getPlayers()) {

        if (existing.getJerseyNumber() ==
                player.getJerseyNumber()) {

            throw new IllegalArgumentException(
                "Jersey number already exists on this team."
            );
        }
    }

    DatabaseManager.savePlayer(player, team);

    team.addPlayer(player);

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
        throw new IllegalArgumentException(
            "Team cannot be null."
        );
    }

    if (findTeamByName(team.getTeamName()) != null) {
        throw new IllegalArgumentException(
            "Team already exists."
        );
    }

    DatabaseManager.saveTeam(team);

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
        throw new IllegalArgumentException(
            "Game cannot be null."
        );
    }

    if (findGameById(game.getGameId()) != null) {
        throw new IllegalArgumentException(
            "Game ID already exists."
        );
    }

    if (!teams.contains(game.getHomeTeam()) ||
        !teams.contains(game.getAwayTeam())) {

        throw new IllegalArgumentException(
            "Both teams must be registered."
        );
    }

    DatabaseManager.saveGame(game);

    games.add(game);

    gameStats.put(
        game.getGameId(), new ArrayList<>()
    );
}

public Team findTeamByName(String teamName){
    for (Team team: teams){
        if( team.getTeamName().equalsIgnoreCase(teamName)){
            return team;
        }
    }
    return null;
}


public void startGame(String gameId) {

    Game game = findGameById(gameId);

    if (game == null) {
        throw new IllegalArgumentException(
            "Game not found."
        );
    }

    game.startGame();

    persistGame(game);
}



public void finishGame(String gameId) {

    Game game = findGameById(gameId);

    if (game == null) {
        throw new IllegalArgumentException(
            "Game not found."
        );
    }

    game.finishGame();

    persistGame(game);
}


public List<Game> getGames() {
    return new ArrayList<>(games);
}

public List<PlayerStats> getGameStats(String gameId) {
    if (!gameStats.containsKey(gameId)) {
        throw new IllegalArgumentException("Game not found.");
    }

    return new ArrayList<>(gameStats.get(gameId));
}

public PlayerStats findPlayerStats(String gameId, Player player) {
    List<PlayerStats> stats = getGameStats(gameId);

    for (PlayerStats playerStats : stats) {
        if (playerStats.getPlayer().equals(player)) {
            return playerStats;
        }
    }

    return null;
}
// THIS MAKES SURE THAT EVERY PLAYER BEGINS THE GAME WITH ZERO STATISTICS
public PlayerStats initializePlayerStats(String gameId, Player player) {
    Game game = findGameById(gameId);

    if (game == null) {
        throw new IllegalArgumentException("Game not found.");
    }

    if (player == null) {
        throw new IllegalArgumentException("Player cannot be null.");
    }

    if (!game.getHomeTeam().hasPlayer(player) &&
        !game.getAwayTeam().hasPlayer(player)) {
        throw new IllegalArgumentException("Player is not part of this game.");
    }

    PlayerStats existingStats = findPlayerStats(gameId, player);

    if (existingStats != null) {
        return existingStats;
    }

    if (game.isFinished()) {
        throw new IllegalStateException("Game is already finished.");
    }

    PlayerStats stats = new PlayerStats(
        player, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
    );

    gameStats.get(gameId).add(stats);

    return stats;
}

private Game requireActiveGame(String gameId) {
    Game game = findGameById(gameId);

    if (game == null) {
        throw new IllegalArgumentException("Game not found.");
    }

    if (game.getStatus() != Game.Status.IN_PROGRESS) {
        throw new IllegalStateException("Game is not in progress.");
    }

    return game;
}

private void persistGame(Game game) {

    DatabaseManager.updateGame(
        game,
        getGameStats(game.getGameId())
    );
}


public void recordShot(String gameId, Player player,
                       int points, boolean made) {

    Game game = requireActiveGame(gameId);

    if (points != 1 && points != 2 && points != 3) {
        throw new IllegalArgumentException(
            "Shot must be worth 1, 2 or 3 points."
        );
    }

    boolean isHome =
        game.getHomeTeam().hasPlayer(player);

    boolean isAway =
        game.getAwayTeam().hasPlayer(player);

    if (isHome == isAway) {
        throw new IllegalArgumentException(
            "Player must belong to exactly one participating team."
        );
    }

    PlayerStats stats =
        initializePlayerStats(gameId, player);

    switch (points) {

        case 1:
            stats.recordFreeThrow(made);
            break;

        case 2:
            stats.recordTwoPointer(made);
            break;

        case 3:
            stats.recordThreePointer(made);
            break;
    }

    if (made) {

        if (isHome) {
            game.addHomePoints(points);
        } else {
            game.addAwayPoints(points);
        }
    }

    // Save statistics, score and history
    persistGame(game);
}


    

public void recordStat(String gameId, Player player,
                       String statType) {

    Game game = requireActiveGame(gameId);

    if (statType == null) {
        throw new IllegalArgumentException(
            "Statistic type is required."
        );
    }

    boolean isHome =
        game.getHomeTeam().hasPlayer(player);

    boolean isAway =
        game.getAwayTeam().hasPlayer(player);

    if (isHome == isAway) {
        throw new IllegalArgumentException(
            "Player must belong to exactly one participating team."
        );
    }

    switch (statType.toLowerCase()) {

        case "rebound":
            initializePlayerStats(gameId, player).addRebound();
            break;

        case "assist":
            initializePlayerStats(gameId, player).addAssist();
            break;

        case "steal":
            initializePlayerStats(gameId, player).addSteal();
            break;

        case "block":
            initializePlayerStats(gameId, player).addBlock();
            break;

        default:
            throw new IllegalArgumentException(
                "Invalid statistic type."
            );
    }

    persistGame(game);
}

public PlayerStats getTopScorer(String gameId) {

    List<PlayerStats> stats = getGameStats(gameId);

    PlayerStats topScorer = null;

    for (PlayerStats playerStats : stats) {

        if (topScorer == null ||
            playerStats.getPoints() > topScorer.getPoints()) {

            topScorer = playerStats;
        }
    }

    return topScorer;
}
public List<Game> getActiveGames() {

    List<Game> activeGames = new ArrayList<>();

    for (Game game : games) {
        if (game.getStatus() == Game.Status.IN_PROGRESS) {
            activeGames.add(game);
        }
    }

    return activeGames;
}
public List<Game> getFinishedGames() {

    List<Game> finishedGames = new ArrayList<>();

    for (Game game : games) {
        if (game.isFinished()) {
            finishedGames.add(game);
        }
    }

    return finishedGames;
}
}
