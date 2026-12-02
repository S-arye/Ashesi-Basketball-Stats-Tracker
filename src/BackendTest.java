import java.time.LocalDate;
public class BackendTest {
    
    public static void main(String[] args) {

        StatsTracker tracker = new StatsTracker();

        // Create teams
        Team home = new Team("Ashesi Lions");
        Team away = new Team("Ashesi Eagles");

        tracker.addTeam(home);
        tracker.addTeam(away);

        // Create players
        Player player1 = new Player("James", 7, "Point Guard");
        Player player2 = new Player("Michael", 23, "Shooting Guard");

        tracker.addPlayer(player1);
        tracker.addPlayer(player2);

        home.addPlayer(player1);
        away.addPlayer(player2);

        // Create a game
        Game game = new Game(
            "G001", home, away, LocalDate.now()
        );

        tracker.addGame(game);

        // Start the game
        tracker.startGame("G001");

        // Record James' shots
        tracker.recordShot("G001", player1, 3, true);
        tracker.recordShot("G001", player1, 2, true);
        tracker.recordShot("G001", player1, 2, false);
        tracker.recordShot("G001", player1, 1, true);

        // Record Michael's shots
        tracker.recordShot("G001", player2, 3, true);
        tracker.recordShot("G001", player2, 2, true);

        // Record other statistics
        tracker.recordStat("G001", player1, "rebound");
        tracker.recordStat("G001", player1, "assist");
        tracker.recordStat("G001", player1, "steal");
        tracker.recordStat("G001", player2, "block");

        // Retrieve James' statistics
        PlayerStats stats = tracker.findPlayerStats(
            "G001", player1
        );

        System.out.println("Player: " + stats.getName());
        System.out.println("Points: " + stats.getPoints());
        System.out.println("Rebounds: " + stats.getRebounds());
        System.out.println("Assists: " + stats.getAssists());
        System.out.println("Steals: " + stats.getSteals());
        System.out.println("FG%: " + stats.getShootingPercentage());

        // Test polymorphism
        Player reference = stats;
        System.out.println("Polymorphism: " + reference.getName());

        // Find the top scorer
        PlayerStats topScorer = tracker.getTopScorer("G001");

        System.out.println("Top scorer: " + topScorer.getName());

        // Finish the game
        tracker.finishGame("G001");

        // Display game summary
        game.printGameSummary();
    }
}

