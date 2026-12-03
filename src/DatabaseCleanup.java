
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DatabaseCleanup {

    public static void main(String[] args) {

        if (!Files.isRegularFile(Path.of("basketball.db"))) {
            System.out.println("Database file not found.");
            return;
        }

        String testTeams = """
            SELECT team_id FROM teams
            WHERE team_name IN (
                'Test Eagles 5bdafdc3-5d48-4ae5-98dd-e1a62d790280',
                'Test Eagles 6a1dc9e4-ee66-4b00-b178-e478c154637f',
                'Test Titans 6a1dc9e4-ee66-4b00-b178-e478c154637f'
            )
            """;

        String testGames =
            "SELECT game_id FROM games " +
            "WHERE home_team_id IN (" + testTeams + ") " +
            "OR away_team_id IN (" + testTeams + ")";

        String testPlayers =
            "SELECT player_id FROM players " +
            "WHERE team_id IN (" + testTeams + ")";

        try (Connection connection =
                DriverManager.getConnection(
                    "jdbc:sqlite:basketball.db"
                );
             Statement statement =
                connection.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON");

            connection.setAutoCommit(false);

            try {

                int stats = statement.executeUpdate(
                    "DELETE FROM player_stats " +
                    "WHERE game_id IN (" + testGames + ") " +
                    "OR player_id IN (" + testPlayers + ")"
                );

                int events = statement.executeUpdate(
                    "DELETE FROM play_by_play " +
                    "WHERE game_id IN (" + testGames + ")"
                );

                int games = statement.executeUpdate(
                    "DELETE FROM games " +
                    "WHERE game_id IN (" + testGames + ")"
                );

                int players = statement.executeUpdate(
                    "DELETE FROM players " +
                    "WHERE player_id IN (" + testPlayers + ")"
                );

                int teams = statement.executeUpdate(
                    "DELETE FROM teams " +
                    "WHERE team_id IN (" + testTeams + ")"
                );

                connection.commit();

                System.out.println(
                    "DATABASE CLEANUP SUCCESSFUL!"
                );

                System.out.println("Statistics removed: " + stats);
                System.out.println("Events removed: " + events);
                System.out.println("Games removed: " + games);
                System.out.println("Players removed: " + players);
                System.out.println("Teams removed: " + teams);

                System.out.println(
                    "All unrelated records have been preserved."
                );

            } catch (SQLException e) {

                connection.rollback();

                System.out.println(
                    "Cleanup failed. Changes reversed."
                );

                e.printStackTrace();
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
}
