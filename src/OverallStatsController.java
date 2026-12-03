import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class OverallStatsController extends BorderPane {

    private final StatsTracker tracker;

    private final TableView<PlayerSummary> playerTable =
            new TableView<>();

    private final TableView<TeamSummary> teamTable =
            new TableView<>();

    private final Label teamCount = new Label();
    private final Label playerCount = new Label();
    private final Label gameCount = new Label();

    public OverallStatsController(StatsTracker tracker) {

        this.tracker = tracker;

        Label heading = new Label("Overall Statistics");

        heading.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        Label description = new Label(
            "Cumulative performance across completed games"
        );

        Button refreshButton = new Button("Refresh Statistics");
        refreshButton.setOnAction(e -> refreshStatistics());

        HBox summary = new HBox(
            30, teamCount, playerCount, gameCount
        );

        summary.setPadding(new Insets(15));

        teamCount.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        playerCount.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        gameCount.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        configurePlayerTable();
        configureTeamTable();

        playerTable.setPrefHeight(260);
        teamTable.setPrefHeight(220);

        VBox content = new VBox(
            18,
            heading,
            description,
            summary,
            refreshButton,
            new Label("Player Leaderboard"),
            playerTable,
            new Label("Team Standings"),
            teamTable
        );

        content.setPadding(new Insets(30));

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);

        setCenter(scrollPane);

        refreshStatistics();
    }

    // Creates a reusable table column
    private <T> TableColumn<T, String> createColumn(
            String heading, Function<T, String> getter) {

        TableColumn<T, String> column =
                new TableColumn<>(heading);

        column.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                getter.apply(data.getValue())
            )
        );

        return column;
    }

    // Configures the player leaderboard
    private void configurePlayerTable() {

        playerTable.getColumns().add(
            createColumn("Player", s -> s.name)
        );

        playerTable.getColumns().add(
            createColumn("Team", s -> s.team)
        );

        playerTable.getColumns().add(
            createColumn("GP", s -> String.valueOf(s.games))
        );

        playerTable.getColumns().add(
            createColumn("PTS", s -> String.valueOf(s.points))
        );

        playerTable.getColumns().add(
            createColumn("PPG", s -> format(s.getPPG()))
        );

        playerTable.getColumns().add(
            createColumn("REB", s -> String.valueOf(s.rebounds))
        );

        playerTable.getColumns().add(
            createColumn("AST", s -> String.valueOf(s.assists))
        );

        playerTable.getColumns().add(
            createColumn("STL", s -> String.valueOf(s.steals))
        );

        playerTable.getColumns().add(
            createColumn("BLK", s -> String.valueOf(s.blocks))
        );

        playerTable.getColumns().add(
            createColumn("FG%", s -> format(s.getFGPercentage()) + "%")
        );

        playerTable.getColumns().add(
            createColumn("3P%", s -> format(s.getThreePercentage()) + "%")
        );

        playerTable.getColumns().add(
            createColumn("FT%", s -> format(s.getFreeThrowPercentage()) + "%")
        );

        playerTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        playerTable.setPlaceholder(
            new Label("No registered players.")
        );

        // Leaderboard is initially sorted by total points.
        // Disable text-based sorting of numerical columns.
        for (TableColumn<PlayerSummary, ?> column :
                playerTable.getColumns()) {

            column.setSortable(false);
        }
    }

    // Configures the team standings table
    private void configureTeamTable() {

        teamTable.getColumns().add(
            createColumn("Team", s -> s.name)
        );

        teamTable.getColumns().add(
            createColumn("GP", s -> String.valueOf(s.games))
        );

        teamTable.getColumns().add(
            createColumn("W", s -> String.valueOf(s.wins))
        );

        teamTable.getColumns().add(
            createColumn("L", s -> String.valueOf(s.losses))
        );

        teamTable.getColumns().add(
            createColumn("T", s -> String.valueOf(s.ties))
        );

        teamTable.getColumns().add(
            createColumn("PF", s -> String.valueOf(s.pointsFor))
        );

        teamTable.getColumns().add(
            createColumn("PA", s -> String.valueOf(s.pointsAgainst))
        );

        teamTable.getColumns().add(
            createColumn("DIFF", s ->
                String.valueOf(s.getPointDifference()))
        );

        teamTable.getColumns().add(
            createColumn("Win%", s ->
                format(s.getWinPercentage()) + "%")
        );

        teamTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        teamTable.setPlaceholder(
            new Label("No registered teams.")
        );

        for (TableColumn<TeamSummary, ?> column :
                teamTable.getColumns()) {

            column.setSortable(false);
        }
    }

    // Refreshes the entire dashboard
    public void refreshStatistics() {

        List<Team> teams = tracker.getTeams();
        List<Player> players = tracker.getPlayers();
        List<Game> games = tracker.getFinishedGames();

        teamCount.setText("Teams: " + teams.size());

        playerCount.setText("Players: " + players.size());

        gameCount.setText(
            "Completed Games: " + games.size()
        );

        playerTable.setItems(
            FXCollections.observableArrayList(
                calculatePlayerStatistics(players, teams, games)
            )
        );

        teamTable.setItems(
            FXCollections.observableArrayList(
                calculateTeamStatistics(teams, games)
            )
        );
    }

    // Calculates cumulative player statistics
    private List<PlayerSummary> calculatePlayerStatistics(
            List<Player> players,
            List<Team> teams,
            List<Game> games) {

        List<PlayerSummary> summaries = new ArrayList<>();

        for (Player player : players) {

            PlayerSummary summary = new PlayerSummary(
                player.getName(),
                findTeamName(player, teams)
            );

            for (Game game : games) {

                List<PlayerStats> statistics =
                    tracker.getGameStats(game.getGameId());

                for (PlayerStats stats : statistics) {

                    if (stats.getPlayer().equals(player)) {

                        summary.games++;

                        summary.points += stats.getPoints();
                        summary.rebounds += stats.getRebounds();
                        summary.assists += stats.getAssists();
                        summary.steals += stats.getSteals();
                        summary.blocks += stats.getBlocks();

                        summary.twoMade +=
                            stats.getTwoPointMade();

                        summary.twoAttempted +=
                            stats.getTwoPointAttempted();

                        summary.threeMade +=
                            stats.getThreePointMade();

                        summary.threeAttempted +=
                            stats.getThreePointAttempted();

                        summary.freeMade +=
                            stats.getFreeThrowMade();

                        summary.freeAttempted +=
                            stats.getFreeThrowAttempted();

                        break;
                    }
                }
            }

            summaries.add(summary);
        }

        // Sort highest total points first
        summaries.sort((a, b) ->
            Integer.compare(b.points, a.points)
        );

        return summaries;
    }

    // Calculates cumulative team statistics
    private List<TeamSummary> calculateTeamStatistics(
            List<Team> teams, List<Game> games) {

        List<TeamSummary> summaries = new ArrayList<>();

        for (Team team : teams) {

            TeamSummary summary =
                new TeamSummary(team.getTeamName());

            for (Game game : games) {

                boolean isHome = game.getHomeTeam() == team;
                boolean isAway = game.getAwayTeam() == team;

                if (!isHome && !isAway) {
                    continue;
                }

                summary.games++;

                int scored = isHome
                    ? game.getHomeScore()
                    : game.getAwayScore();

                int conceded = isHome
                    ? game.getAwayScore()
                    : game.getHomeScore();

                summary.pointsFor += scored;
                summary.pointsAgainst += conceded;

                if (scored > conceded) {
                    summary.wins++;

                } else if (scored < conceded) {
                    summary.losses++;

                } else {
                    summary.ties++;
                }
            }

            summaries.add(summary);
        }

        // Sort by win percentage, then point difference
        summaries.sort((a, b) -> {

            int comparison = Double.compare(
                b.getWinPercentage(),
                a.getWinPercentage()
            );

            if (comparison != 0) {
                return comparison;
            }

            return Integer.compare(
                b.getPointDifference(),
                a.getPointDifference()
            );
        });

        return summaries;
    }

    // Finds a player's registered team
    private String findTeamName(
            Player player, List<Team> teams) {

        for (Team team : teams) {

            if (team.hasPlayer(player)) {
                return team.getTeamName();
            }
        }

        return "Unassigned";
    }

    private static String format(double value) {

        return String.format(Locale.US, "%.1f", value);
    }

    // Stores cumulative player statistics
    private static class PlayerSummary {

        private String name;
        private String team;

        private int games;
        private int points;
        private int rebounds;
        private int assists;
        private int steals;
        private int blocks;

        private int twoMade;
        private int twoAttempted;

        private int threeMade;
        private int threeAttempted;

        private int freeMade;
        private int freeAttempted;

        public PlayerSummary(String name, String team) {

            this.name = name;
            this.team = team;
        }

        public double getPPG() {

            if (games == 0) {
                return 0.0;
            }

            return (double) points / games;
        }

        public double getFGPercentage() {

            int made = twoMade + threeMade;
            int attempted = twoAttempted + threeAttempted;

            if (attempted == 0) {
                return 0.0;
            }

            return (double) made / attempted * 100;
        }

        public double getThreePercentage() {

            if (threeAttempted == 0) {
                return 0.0;
            }

            return (double) threeMade /
                threeAttempted * 100;
        }

        public double getFreeThrowPercentage() {

            if (freeAttempted == 0) {
                return 0.0;
            }

            return (double) freeMade /
                freeAttempted * 100;
        }
    }

    // Stores cumulative team statistics
    private static class TeamSummary {

        private String name;

        private int games;
        private int wins;
        private int losses;
        private int ties;

        private int pointsFor;
        private int pointsAgainst;

        public TeamSummary(String name) {
            this.name = name;
        }

        public double getWinPercentage() {

            if (games == 0) {
                return 0.0;
            }

            return (double) wins / games * 100;
        }

        public int getPointDifference() {

            return pointsFor - pointsAgainst;
        }
    }
}
