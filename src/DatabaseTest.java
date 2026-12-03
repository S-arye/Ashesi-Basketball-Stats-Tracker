
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DatabaseTest {

    public static void main(String[] args) {

        DatabaseManager.initializeDatabase();

        String testId = UUID.randomUUID().toString();

        // Create two teams
        Team home = new Team("Test Eagles " + testId);
        Team away = new Team("Test Titans " + testId);

        DatabaseManager.saveTeam(home);
        DatabaseManager.saveTeam(away);

        // Create players
        Player james = new Player("James", 7, "Point Guard");
        Player michael = new Player("Michael", 23, "Shooting Guard");

        home.addPlayer(james);
        away.addPlayer(michael);

        DatabaseManager.savePlayer(james, home);
        DatabaseManager.savePlayer(michael, away);

        // Create and save a game
        Game game = new Game(
            testId,
            home,
            away,
            LocalDate.now()
        );

        DatabaseManager.saveGame(game);

        game.startGame();

        // James: 6 points
        PlayerStats jamesStats = new PlayerStats(
            james,
            1, 1,
            1, 2,
            1, 1,
            2, 3, 1, 0
        );

        game.addHomePoints(2);
        game.addHomePoints(3);
        game.addHomePoints(1);

        // Michael: 5 points
        PlayerStats michaelStats = new PlayerStats(
            michael,
            1, 2,
            1, 1,
            0, 0,
            1, 2, 0, 1
        );

        game.addAwayPoints(2);
        game.addAwayPoints(3);

        game.finishGame();

        // Save game and statistics together
        DatabaseManager.updateGame(
            game,
            List.of(jamesStats, michaelStats)
        );

        System.out.println("\nGAME SAVED SUCCESSFULLY!");

        // Retrieve everything from the database
        List<Team> loadedTeams =
            DatabaseManager.loadTeams();

        List<Player> loadedPlayers =
            DatabaseManager.loadPlayers(loadedTeams);

        List<Game> loadedGames =
            DatabaseManager.loadGames(loadedTeams);

        Map<String, List<PlayerStats>> loadedStats =
            DatabaseManager.loadGameStats(
                loadedTeams, loadedGames
            );

        // Locate the game we just saved
        Game restoredGame = null;

        for (Game savedGame : loadedGames) {

            if (savedGame.getGameId().equals(testId)) {
                restoredGame = savedGame;
                break;
            }
        }

        if (restoredGame == null) {
            throw new IllegalStateException(
                "Game restoration failed."
            );
        }

        System.out.println("\nRESTORED GAME");
        System.out.println("Status: " + restoredGame.getStatus());

        System.out.println(
            "Score: " + restoredGame.getHomeScore()
            + " - " + restoredGame.getAwayScore()
        );

        System.out.println(
            "Winner: " + restoredGame.getWinner()
        );

        System.out.println(
            "Winning margin: " + restoredGame.getMargin()
        );

        System.out.println("\nRESTORED PLAYER STATISTICS");

        for (PlayerStats stats : loadedStats.get(testId)) {

            System.out.println("\nPlayer: " + stats.getName());
            System.out.println("Points: " + stats.getPoints());
            System.out.println("Rebounds: " + stats.getRebounds());
            System.out.println("Assists: " + stats.getAssists());
            System.out.println("Steals: " + stats.getSteals());
            System.out.println("Blocks: " + stats.getBlocks());

            System.out.printf(
                "Shooting percentage: %.2f%%%n",
                stats.getShootingPercentage()
            );
        }

        System.out.println("\nRESTORED PLAY-BY-PLAY");

        for (String event : restoredGame.getPlayByPlay()) {
            System.out.println(event);
        }

        System.out.println("\nDATABASE TEST COMPLETED!");
    }
}
