import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DATABASE_URL =
            "jdbc:sqlite:basketball.db";

    // Establishes a connection to the database
    public static Connection getConnection() throws SQLException {

        Connection connection =
                DriverManager.getConnection(DATABASE_URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }

    // Creates all the required database tables
    public static void initializeDatabase() {

        String teamsTable = """
            CREATE TABLE IF NOT EXISTS teams (
                team_id INTEGER PRIMARY KEY AUTOINCREMENT,
                team_name TEXT NOT NULL COLLATE NOCASE UNIQUE
            )
            """;

        String playersTable = """
            CREATE TABLE IF NOT EXISTS players (
                player_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                jersey_number INTEGER NOT NULL
                    CHECK(jersey_number BETWEEN 0 AND 99),
                position TEXT NOT NULL,
                team_id INTEGER NOT NULL,
                FOREIGN KEY(team_id) REFERENCES teams(team_id),
                UNIQUE(team_id, jersey_number)
            )
            """;

        String gamesTable = """
            CREATE TABLE IF NOT EXISTS games (
                game_id TEXT PRIMARY KEY,
                home_team_id INTEGER NOT NULL,
                away_team_id INTEGER NOT NULL,
                game_date TEXT NOT NULL,
                home_score INTEGER NOT NULL DEFAULT 0,
                away_score INTEGER NOT NULL DEFAULT 0,
                status TEXT NOT NULL DEFAULT 'SCHEDULED',
                CHECK(home_team_id != away_team_id),
                CHECK(home_score >= 0 AND away_score >= 0),
                CHECK(status IN ('SCHEDULED', 'IN_PROGRESS', 'FINAL')),
                FOREIGN KEY(home_team_id) REFERENCES teams(team_id),
                FOREIGN KEY(away_team_id) REFERENCES teams(team_id)
            )
            """;

        String statsTable = """
            CREATE TABLE IF NOT EXISTS player_stats (
                stat_id INTEGER PRIMARY KEY AUTOINCREMENT,
                game_id TEXT NOT NULL,
                player_id INTEGER NOT NULL,
                two_point_made INTEGER NOT NULL DEFAULT 0,
                two_point_attempted INTEGER NOT NULL DEFAULT 0,
                three_point_made INTEGER NOT NULL DEFAULT 0,
                three_point_attempted INTEGER NOT NULL DEFAULT 0,
                free_throw_made INTEGER NOT NULL DEFAULT 0,
                free_throw_attempted INTEGER NOT NULL DEFAULT 0,
                rebounds INTEGER NOT NULL DEFAULT 0,
                assists INTEGER NOT NULL DEFAULT 0,
                steals INTEGER NOT NULL DEFAULT 0,
                blocks INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(game_id) REFERENCES games(game_id),
                FOREIGN KEY(player_id) REFERENCES players(player_id),
                UNIQUE(game_id, player_id)
            )
            """;

        String playByPlayTable = """
            CREATE TABLE IF NOT EXISTS play_by_play (
                event_id INTEGER PRIMARY KEY AUTOINCREMENT,
                game_id TEXT NOT NULL,
                event_description TEXT NOT NULL,
                FOREIGN KEY(game_id) REFERENCES games(game_id)
            )
            """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            connection.setAutoCommit(false);

            try {
                statement.execute(teamsTable);
                statement.execute(playersTable);
                statement.execute(gamesTable);
                statement.execute(statsTable);
                statement.execute(playByPlayTable);

                connection.commit();

                System.out.println(
                    "All database tables created successfully!"
                );

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Database initialization failed.", e
            );
        }
    }

    // Tests database initialization
    public static void main(String[] args) {
        initializeDatabase();
    }


public static void saveTeam(Team team) {

    String sql = "INSERT INTO teams (team_name) VALUES (?)";

    try (Connection connection = getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, team.getTeamName());

        statement.executeUpdate();

    } catch (SQLException e) {

        throw new IllegalStateException(
            "Failed to save team: " + e.getMessage(), e
        );
    }
}

private static int getTeamId(Connection connection, Team team)
        throws SQLException {

    String sql = """
        SELECT team_id FROM teams
        WHERE team_name = ?
        """;

    try (PreparedStatement statement =
            connection.prepareStatement(sql)) {

        statement.setString(1, team.getTeamName());

        try (ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt("team_id");
            }
        }
    }

    throw new SQLException("Team not found in database.");
}

public static void savePlayer(Player player, Team team) {

    String sql = """
        INSERT INTO players
        (name, jersey_number, position, team_id)
        VALUES (?, ?, ?, ?)
        """;

    try (Connection connection = getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        int teamId = getTeamId(connection, team);

        statement.setString(1, player.getName());
        statement.setInt(2, player.getJerseyNumber());
        statement.setString(3, player.getPosition());
        statement.setInt(4, teamId);

        statement.executeUpdate();

    } catch (SQLException e) {

        throw new IllegalStateException(
            "Failed to save player: " + e.getMessage(), e
        );
    }
}

public static List<Team> loadTeams() {

    List<Team> teams = new ArrayList<>();

    String sql = """
        SELECT team_name FROM teams
        ORDER BY team_id
        """;

    try (Connection connection = getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {

            Team team = new Team(
                result.getString("team_name")
            );

            teams.add(team);
        }

    } catch (SQLException e) {

        throw new IllegalStateException(
            "Failed to load teams: " + e.getMessage(), e
        );
    }

    return teams;
}

public static List<Player> loadPlayers(List<Team> teams) {

    List<Player> players = new ArrayList<>();

    String sql = """
        SELECT players.name,
               players.jersey_number,
               players.position,
               teams.team_name
        FROM players
        JOIN teams
        ON players.team_id = teams.team_id
        ORDER BY players.player_id
        """;

    try (Connection connection = getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {

            Player player = new Player(
                result.getString("name"),
                result.getInt("jersey_number"),
                result.getString("position")
            );

            String teamName = result.getString("team_name");

            boolean assigned = false;

            for (Team team : teams) {

                if (team.getTeamName().equalsIgnoreCase(teamName)) {

                    team.addPlayer(player);
                    assigned = true;
                    break;
                }
            }

            if (!assigned) {
                throw new SQLException(
                    "Player's team could not be restored."
                );
            }

            players.add(player);
        }

    } catch (SQLException e) {

        throw new IllegalStateException(
            "Failed to load players: " + e.getMessage(), e
        );
    }

    return players;
}
public static void saveGame(Game game) {

    String sql = """
        INSERT INTO games
        (game_id, home_team_id, away_team_id,
         game_date, home_score, away_score, status)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

    try (Connection connection = getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, game.getGameId());

        statement.setInt(2,
            getTeamId(connection, game.getHomeTeam()));

        statement.setInt(3,
            getTeamId(connection, game.getAwayTeam()));

        statement.setString(4, game.getDate().toString());
        statement.setInt(5, game.getHomeScore());
        statement.setInt(6, game.getAwayScore());
        statement.setString(7, game.getStatus().name());

        statement.executeUpdate();

    } catch (SQLException e) {

        throw new IllegalStateException(
            "Failed to save game: " + e.getMessage(), e
        );
    }
}


public static void updateGame(
        Game game, List<PlayerStats> statistics) {

    String sql = """
        UPDATE games
        SET home_score = ?,
            away_score = ?,
            status = ?
        WHERE game_id = ?
        """;

    try (Connection connection = getConnection()) {

        connection.setAutoCommit(false);

        try {

            // Update the game
            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setInt(1, game.getHomeScore());
                statement.setInt(2, game.getAwayScore());
                statement.setString(3, game.getStatus().name());
                statement.setString(4, game.getGameId());

                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Game not found.");
                }
            }

            // Save individual player statistics
            for (PlayerStats stats : statistics) {
                savePlayerStats(connection, game, stats);
            }

            // Remove the previous saved history
            try (PreparedStatement statement =
                    connection.prepareStatement(
                        "DELETE FROM play_by_play WHERE game_id = ?"
                    )) {

                statement.setString(1, game.getGameId());
                statement.executeUpdate();
            }

            // Save the updated history
            try (PreparedStatement statement =
                    connection.prepareStatement("""
                        INSERT INTO play_by_play
                        (game_id, event_description)
                        VALUES (?, ?)
                        """)) {

                for (String event : game.getPlayByPlay()) {

                    statement.setString(1, game.getGameId());
                    statement.setString(2, event);
                    statement.addBatch();
                }

                statement.executeBatch();
            }

            connection.commit();

        } catch (SQLException | RuntimeException e) {

            connection.rollback();
            throw e;
        }

    } catch (SQLException e) {

        throw new IllegalStateException(
            "Failed to update game: " + e.getMessage(), e
        );
    }
}


private static List<String> loadPlayByPlay(
        Connection connection, String gameId)
        throws SQLException {

    List<String> events = new ArrayList<>();

    String sql = """
        SELECT event_description
        FROM play_by_play
        WHERE game_id = ?
        ORDER BY event_id
        """;

    try (PreparedStatement statement =
            connection.prepareStatement(sql)) {

        statement.setString(1, gameId);

        try (ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                events.add(
                    result.getString("event_description")
                );
            }
        }
    }

    return events;
}

private static Team findTeam(List<Team> teams, String name)
        throws SQLException {

    for (Team team : teams) {

        if (team.getTeamName().equalsIgnoreCase(name)) {
            return team;
        }
    }

    throw new SQLException("Team not found: " + name);
}

public static List<Game> loadGames(List<Team> teams) {

    List<Game> games = new ArrayList<>();

    String sql = """
        SELECT games.*,
               home.team_name AS home_name,
               away.team_name AS away_name
        FROM games
        JOIN teams home
            ON games.home_team_id = home.team_id
        JOIN teams away
            ON games.away_team_id = away.team_id
        ORDER BY game_date, game_id
        """;

    try (Connection connection = getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {

            String gameId = result.getString("game_id");

            Team homeTeam = findTeam(
                teams, result.getString("home_name")
            );

            Team awayTeam = findTeam(
                teams, result.getString("away_name")
            );

            Game game = new Game(
                gameId,
                homeTeam,
                awayTeam,
                LocalDate.parse(
                    result.getString("game_date")
                ),
                result.getInt("home_score"),
                result.getInt("away_score"),
                Game.Status.valueOf(
                    result.getString("status")
                ),
                loadPlayByPlay(connection, gameId)
            );

            games.add(game);
        }

    } catch (SQLException e) {

        throw new IllegalStateException(
            "Failed to load games: " + e.getMessage(), e
        );
    }

    return games;
}

private static int getPlayerId(
        Connection connection, Player player, Team team)
        throws SQLException {

    String sql = """
        SELECT player_id FROM players
        WHERE team_id = ? AND jersey_number = ?
        """;

    try (PreparedStatement statement =
            connection.prepareStatement(sql)) {

        statement.setInt(1, getTeamId(connection, team));
        statement.setInt(2, player.getJerseyNumber());

        try (ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt("player_id");
            }
        }
    }

    throw new SQLException("Player not found in database.");
}

private static void savePlayerStats(
        Connection connection, Game game, PlayerStats stats)
        throws SQLException {

    Player player = stats.getPlayer();

    boolean isHome = game.getHomeTeam().hasPlayer(player);
    boolean isAway = game.getAwayTeam().hasPlayer(player);

    if (isHome == isAway) {
        throw new SQLException(
            "Player must belong to exactly one participating team."
        );
    }

    Team team = isHome
        ? game.getHomeTeam()
        : game.getAwayTeam();

    int playerId = getPlayerId(connection, player, team);

    String sql = """
        INSERT INTO player_stats (
            game_id, player_id,
            two_point_made, two_point_attempted,
            three_point_made, three_point_attempted,
            free_throw_made, free_throw_attempted,
            rebounds, assists, steals, blocks
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)

        ON CONFLICT(game_id, player_id)
        DO UPDATE SET
            two_point_made = excluded.two_point_made,
            two_point_attempted = excluded.two_point_attempted,
            three_point_made = excluded.three_point_made,
            three_point_attempted = excluded.three_point_attempted,
            free_throw_made = excluded.free_throw_made,
            free_throw_attempted = excluded.free_throw_attempted,
            rebounds = excluded.rebounds,
            assists = excluded.assists,
            steals = excluded.steals,
            blocks = excluded.blocks
        """;

    try (PreparedStatement statement =
            connection.prepareStatement(sql)) {

        statement.setString(1, game.getGameId());
        statement.setInt(2, playerId);
        statement.setInt(3, stats.getTwoPointMade());
        statement.setInt(4, stats.getTwoPointAttempted());
        statement.setInt(5, stats.getThreePointMade());
        statement.setInt(6, stats.getThreePointAttempted());
        statement.setInt(7, stats.getFreeThrowMade());
        statement.setInt(8, stats.getFreeThrowAttempted());
        statement.setInt(9, stats.getRebounds());
        statement.setInt(10, stats.getAssists());
        statement.setInt(11, stats.getSteals());
        statement.setInt(12, stats.getBlocks());

        statement.executeUpdate();
    }
}

private static Player findPlayer(
        List<Team> teams, String teamName, int jerseyNumber)
        throws SQLException {

    Team team = findTeam(teams, teamName);

    for (Player player : team.getPlayers()) {

        if (player.getJerseyNumber() == jerseyNumber) {
            return player;
        }
    }

    throw new SQLException("Player could not be restored.");
}

public static Map<String, List<PlayerStats>> loadGameStats(
        List<Team> teams, List<Game> games) {

    Map<String, List<PlayerStats>> gameStats =
            new HashMap<>();

    for (Game game : games) {
        gameStats.put(game.getGameId(), new ArrayList<>());
    }

    String sql = """
        SELECT player_stats.*,
               players.jersey_number,
               teams.team_name
        FROM player_stats
        JOIN players
            ON player_stats.player_id = players.player_id
        JOIN teams
            ON players.team_id = teams.team_id
        ORDER BY player_stats.stat_id
        """;

    try (Connection connection = getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {

            String gameId = result.getString("game_id");

            Player player = findPlayer(
                teams,
                result.getString("team_name"),
                result.getInt("jersey_number")
            );

            PlayerStats stats = new PlayerStats(
                player,
                result.getInt("two_point_made"),
                result.getInt("two_point_attempted"),
                result.getInt("three_point_made"),
                result.getInt("three_point_attempted"),
                result.getInt("free_throw_made"),
                result.getInt("free_throw_attempted"),
                result.getInt("rebounds"),
                result.getInt("assists"),
                result.getInt("steals"),
                result.getInt("blocks")
            );

            if (!gameStats.containsKey(gameId)) {
                throw new SQLException("Game not found.");
            }

            gameStats.get(gameId).add(stats);
        }

    } catch (SQLException e) {

        throw new IllegalStateException(
            "Failed to load player statistics: "
            + e.getMessage(), e
        );
    }

    return gameStats;
}

}
