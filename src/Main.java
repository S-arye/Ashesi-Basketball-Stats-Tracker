import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        try {

            // Initialize backend and restore saved records
            StatsTracker tracker = new StatsTracker();

            ObservableList<Team> teams =
                FXCollections.observableArrayList(
                    tracker.getTeams()
                );

            // Create all six screens
            TeamController teamScreen =
                new TeamController(teams, tracker);

            PlayerController playerScreen =
                new PlayerController(teams, tracker);

            GameController gameScreen =
                new GameController(teams, tracker);

            LiveStatsController liveScreen =
                new LiveStatsController(tracker);

            ResultsController resultsScreen =
                new ResultsController(tracker);

            OverallStatsController overallScreen =
                new OverallStatsController(tracker);

            // Teams tab
            Tab teamTab = new Tab("Teams", teamScreen);
            teamTab.setClosable(false);

            // Players tab
            Tab playerTab = new Tab("Players", playerScreen);
            playerTab.setClosable(false);

            // Games tab
            Tab gameTab = new Tab("Games", gameScreen);
            gameTab.setClosable(false);

            gameTab.setOnSelectionChanged(e -> {

                if (gameTab.isSelected()) {
                    gameScreen.refreshGames();
                }
            });

            // Live Statistics tab
            Tab liveTab = new Tab(
                "Live Statistics", liveScreen
            );

            liveTab.setClosable(false);

            liveTab.setOnSelectionChanged(e -> {

                if (liveTab.isSelected()) {
                    liveScreen.refreshGames();
                }
            });

            // Results tab
            Tab resultsTab = new Tab(
                "Results", resultsScreen
            );

            resultsTab.setClosable(false);

            resultsTab.setOnSelectionChanged(e -> {

                if (resultsTab.isSelected()) {
                    resultsScreen.refreshGames();
                }
            });

            // Overall Statistics tab
            Tab overallTab = new Tab(
                "Overall Statistics", overallScreen
            );

            overallTab.setClosable(false);

            overallTab.setOnSelectionChanged(e -> {

                if (overallTab.isSelected()) {
                    overallScreen.refreshStatistics();
                }
            });

            // Add all tabs
            TabPane tabPane = new TabPane();

            tabPane.getTabs().addAll(
                teamTab,
                playerTab,
                gameTab,
                liveTab,
                resultsTab,
                overallTab
            );

            // Create application window
            Scene scene = new Scene(
                tabPane, 1200, 800
            );

            // Apply CSS styling
            scene.getStylesheets().add(
                getClass()
                    .getResource("style.css")
                    .toExternalForm()
            );

            stage.setTitle(
                "Ashesi Basketball Statistics Tracker"
            );

            stage.setScene(scene);
            stage.show();

        } catch (RuntimeException ex) {

            ex.printStackTrace();

            Alert alert = new Alert(
                Alert.AlertType.ERROR
            );

            alert.setTitle("Application Error");

            alert.setHeaderText(
                "Unable to start the application"
            );

            alert.setContentText(ex.getMessage());

            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

