
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
       
        StatsTracker tracker = new StatsTracker();

        // Create one shared list of teams
        ObservableList<Team> teams =
                FXCollections.observableArrayList();

        // Create both screens using the same team list
        TeamController teamScreen =
                new TeamController(teams, tracker);

        PlayerController playerScreen =
                new PlayerController(teams);

        // Create the Teams tab
        Tab teamTab = new Tab("Teams", teamScreen);
        teamTab.setClosable(false);

        // Create the Players tab
        Tab playerTab = new Tab("Players", playerScreen);
        playerTab.setClosable(false);

        // Add both tabs to the application
        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(teamTab, playerTab);

        // Create the window
        Scene scene = new Scene(tabPane, 1000, 700);

        stage.setTitle("Ashesi Basketball Statistics Tracker");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
