import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public class StatsTracker {

    private List<Player> players;
    private List<Team> teams;
    private List<Game> games;

    private Map<String, List<PlayerStats>> gameStats;

    // Initialize database and restore saved records
    public StatsTracker() {

        DatabaseManager.initializeDatabase();

        teams = DatabaseManager.loadTeams();

        players = DatabaseManager.loadPlayers(teams);

        games = DatabaseManager.loadGames(teams);

        gameStats = DatabaseManager.loadGameStats(
            teams, games
        );
    }

    // Legacy method retained for compatibility
    public void addPlayer(Player player) {

        if (player == null) {
            throw new IllegalArgumentException(
                "Player cannot be null."
            );
        }

        if (players.contains(player)) {
            throw new IllegalArgumentException(
                "Player already exists."
            );
        }

        players.add(player);
    }

    // Registers a player and saves their team association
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

        if (players.contains(player) ||
            team.hasPlayer(player)) {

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

        // Save before updating memory
        DatabaseManager.savePlayer(player, team);

        team.addPlayer(player);
        players.add(player);
    }

    public List<Player> getPlayers() {

        return new ArrayList<>(players);
    }

    public Player findPlayerByName(String name) {

        for (Player player : players) {

            if (player.getName() != null &&
                player.getName().equalsIgnoreCase(name)) {

                return player;
            }
        }

        return null;
    }

    // Registers a team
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

    public Team findTeamByName(String teamName) {

        for (Team team : teams) {

            if (team.getTeamName()
                    .equalsIgnoreCase(teamName)) {

                return team;
            }
        }

        return null;
    }

    public Game findGameById(String gameId) {

        for (Game game : games) {

            if (game.getGameId().equals(gameId)) {
                return game;
            }
        }

        return null;
    }

    // Registers a new game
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

    // Creates an independent copy of a game
    private Game copyGame(Game game) {

        return new Game(
            game.getGameId(),
            game.getHomeTeam(),
            game.getAwayTeam(),
            game.getDate(),
            game.getHomeScore(),
            game.getAwayScore(),
            game.getStatus(),
            game.getPlayByPlay()
        );
    }

    // Creates an independent copy of player statistics
    private PlayerStats copyPlayerStats(PlayerStats stats) {

        return new PlayerStats(
            stats.getPlayer(),
            stats.getTwoPointMade(),
            stats.getTwoPointAttempted(),
            stats.getThreePointMade(),
            stats.getThreePointAttempted(),
            stats.getFreeThrowMade(),
            stats.getFreeThrowAttempted(),
            stats.getRebounds(),
            stats.getAssists(),
            stats.getSteals(),
            stats.getBlocks()
        );
    }

    // Copies all statistics associated with a game
    private List<PlayerStats> copyGameStats(String gameId) {

        List<PlayerStats> copies = new ArrayList<>();

        for (PlayerStats stats : getGameStats(gameId)) {

            copies.add(copyPlayerStats(stats));
        }

        return copies;
    }

    // Starts a game after successful database storage
    public void startGame(String gameId) {

        Game game = findGameById(gameId);

        if (game == null) {
            throw new IllegalArgumentException(
                "Game not found."
            );
        }

        Game updatedGame = copyGame(game);

        updatedGame.startGame();

        DatabaseManager.updateGame(
            updatedGame,
            getGameStats(gameId)
        );

        game.startGame();
    }

    // Finishes a game after successful database storage
    public void finishGame(String gameId) {

        Game game = findGameById(gameId);

        if (game == null) {
            throw new IllegalArgumentException(
                "Game not found."
            );
        }

        Game updatedGame = copyGame(game);

        updatedGame.finishGame();

        DatabaseManager.updateGame(
            updatedGame,
            getGameStats(gameId)
        );

        game.finishGame();
    }

    public List<Game> getGames() {

        return new ArrayList<>(games);
    }

    public List<PlayerStats> getGameStats(String gameId) {

        if (!gameStats.containsKey(gameId)) {
            throw new IllegalArgumentException(
                "Game not found."
            );
        }

        return new ArrayList<>(gameStats.get(gameId));
    }

    public PlayerStats findPlayerStats(
            String gameId, Player player) {

        for (PlayerStats stats : getGameStats(gameId)) {

            if (stats.getPlayer().equals(player)) {
                return stats;
            }
        }

        return null;
    }

    // Creates an empty player statistics object
    private PlayerStats createEmptyStats(Player player) {

        return new PlayerStats(
            player,
            0, 0,
            0, 0,
            0, 0,
            0, 0, 0, 0
        );
    }

    // Ensures the player belongs to one participating team
    private void validateGamePlayer(Game game, Player player) {

        if (player == null) {
            throw new IllegalArgumentException(
                "Player cannot be null."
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
    }

    // Initializes player statistics
    public PlayerStats initializePlayerStats(
            String gameId, Player player) {

        Game game = findGameById(gameId);

        if (game == null) {
            throw new IllegalArgumentException(
                "Game not found."
            );
        }

        validateGamePlayer(game, player);

        PlayerStats existingStats =
            findPlayerStats(gameId, player);

        if (existingStats != null) {
            return existingStats;
        }

        if (game.isFinished()) {
            throw new IllegalStateException(
                "Game is already finished."
            );
        }

        PlayerStats stats = createEmptyStats(player);

        gameStats.get(gameId).add(stats);

        return stats;
    }

    // Ensures a game is currently active
    private Game requireActiveGame(String gameId) {

        Game game = findGameById(gameId);

        if (game == null) {
            throw new IllegalArgumentException(
                "Game not found."
            );
        }

        if (game.getStatus() != Game.Status.IN_PROGRESS) {

            throw new IllegalStateException(
                "Game is not in progress."
            );
        }

        return game;
    }

    // Finds or creates statistics in a temporary list
    private PlayerStats findOrCreateStats(
            List<PlayerStats> statistics,
            Player player) {

        for (PlayerStats stats : statistics) {

            if (stats.getPlayer().equals(player)) {
                return stats;
            }
        }

        PlayerStats stats = createEmptyStats(player);

        statistics.add(stats);

        return stats;
    }

    // Applies a shot to player statistics
    private void applyShot(
            PlayerStats stats, int points, boolean made) {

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

            default:
                throw new IllegalArgumentException(
                    "Shot must be worth 1, 2 or 3 points."
                );
        }
    }

    // Updates the appropriate team's score
    private void applyScore(
            Game game, Player player, int points) {

        if (game.getHomeTeam().hasPlayer(player)) {

            game.addHomePoints(points);

        } else {

            game.addAwayPoints(points);
        }
    }

    // Records a made or missed shot
    public void recordShot(
            String gameId,
            Player player,
            int points,
            boolean made) {

        Game game = requireActiveGame(gameId);

        validateGamePlayer(game, player);

        if (points != 1 && points != 2 && points != 3) {

            throw new IllegalArgumentException(
                "Shot must be worth 1, 2 or 3 points."
            );
        }

        // Prepare temporary copies
        Game updatedGame = copyGame(game);

        List<PlayerStats> updatedStats =
            copyGameStats(gameId);

        PlayerStats temporaryStats =
            findOrCreateStats(updatedStats, player);

        applyShot(temporaryStats, points, made);

        if (made) {

            applyScore(updatedGame, player, points);
        }

        // Save before changing the original objects
        DatabaseManager.updateGame(
            updatedGame, updatedStats
        );

        PlayerStats originalStats =
            initializePlayerStats(gameId, player);

        applyShot(originalStats, points, made);

        if (made) {

            applyScore(game, player, points);
        }
    }

    // Applies a non-shooting statistic
    private void applyStat(
            PlayerStats stats, String statType) {

        switch (statType) {

            case "rebound":
                stats.addRebound();
                break;

            case "assist":
                stats.addAssist();
                break;

            case "steal":
                stats.addSteal();
                break;

            case "block":
                stats.addBlock();
                break;

            default:
                throw new IllegalArgumentException(
                    "Invalid statistic type."
                );
        }
    }

    // Records rebounds, assists, steals and blocks
    public void recordStat(
            String gameId,
            Player player,
            String statType) {

        Game game = requireActiveGame(gameId);

        validateGamePlayer(game, player);

        if (statType == null) {

            throw new IllegalArgumentException(
                "Statistic type is required."
            );
        }

        String normalizedType =
            statType.trim().toLowerCase(Locale.ROOT);

        List<PlayerStats> updatedStats =
            copyGameStats(gameId);

        PlayerStats temporaryStats =
            findOrCreateStats(updatedStats, player);

        applyStat(temporaryStats, normalizedType);

        // Save before modifying original statistics
        DatabaseManager.updateGame(
            game, updatedStats
        );

        PlayerStats originalStats =
            initializePlayerStats(gameId, player);

        applyStat(originalStats, normalizedType);
    }

    // Finds the highest-scoring player in a game
    public PlayerStats getTopScorer(String gameId) {

        PlayerStats topScorer = null;

        for (PlayerStats stats : getGameStats(gameId)) {

            if (topScorer == null ||
                stats.getPoints() > topScorer.getPoints()) {

                topScorer = stats;
            }
        }

        return topScorer;
    }

    // Returns all currently active games
    public List<Game> getActiveGames() {

        List<Game> activeGames = new ArrayList<>();

        for (Game game : games) {

            if (game.getStatus() == Game.Status.IN_PROGRESS) {

                activeGames.add(game);
            }
        }

        return activeGames;
    }

    // Returns all completed games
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
