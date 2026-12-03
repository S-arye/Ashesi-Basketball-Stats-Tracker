import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class LiveStatsController extends BorderPane {

    private StatsTracker tracker;

    private ComboBox<Game> gameBox;
    private ComboBox<Player> playerBox;

    private Label scoreboard;
    private Label statusLabel;

    private TableView<PlayerStats> statsTable;

    private ObservableList<PlayerStats> stats =
            FXCollections.observableArrayList();

    public LiveStatsController(StatsTracker tracker) {

        this.tracker = tracker;

        Label heading = new Label("Live Game Statistics");
        heading.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        // Game selection
        gameBox = new ComboBox<>();
        gameBox.setPromptText("Select an active game");
        gameBox.setPrefWidth(350);
        gameBox.setOnAction(e -> selectGame());

        // Scoreboard
        scoreboard = new Label("0 - 0");
        scoreboard.setStyle(
            "-fx-font-size: 36px; -fx-font-weight: bold;"
        );

        statusLabel = new Label("No game selected");

        // Player selection
        playerBox = new ComboBox<>();
        playerBox.setPromptText("Select a player");
        playerBox.setPrefWidth(300);

        // Made shots
        Button freeThrow = new Button("+1 Free Throw");
        Button twoPointer = new Button("+2 Points");
        Button threePointer = new Button("+3 Points");

        freeThrow.setOnAction(e -> recordShot(1, true));
        twoPointer.setOnAction(e -> recordShot(2, true));
        threePointer.setOnAction(e -> recordShot(3, true));

        HBox madeShots = new HBox(
            10, freeThrow, twoPointer, threePointer
        );

        // Missed shots
        Button missedFT = new Button("Missed Free Throw");
        Button missedTwo = new Button("Missed 2PT");
        Button missedThree = new Button("Missed 3PT");

        missedFT.setOnAction(e -> recordShot(1, false));
        missedTwo.setOnAction(e -> recordShot(2, false));
        missedThree.setOnAction(e -> recordShot(3, false));

        HBox missedShots = new HBox(
            10, missedFT, missedTwo, missedThree
        );

        // Other basketball statistics
        Button rebound = new Button("Rebound");
        Button assist = new Button("Assist");
        Button steal = new Button("Steal");
        Button block = new Button("Block");

        rebound.setOnAction(e -> recordStat("rebound"));
        assist.setOnAction(e -> recordStat("assist"));
        steal.setOnAction(e -> recordStat("steal"));
        block.setOnAction(e -> recordStat("block"));

        HBox otherStats = new HBox(
            10, rebound, assist, steal, block
        );

        // Statistics table
        statsTable = new TableView<>();

        TableColumn<PlayerStats, String> nameColumn =
                new TableColumn<>("Player");

        nameColumn.setCellValueFactory(
            new PropertyValueFactory<>("name")
        );

        TableColumn<PlayerStats, Integer> pointsColumn =
                new TableColumn<>("PTS");

        pointsColumn.setCellValueFactory(
            new PropertyValueFactory<>("points")
        );

        TableColumn<PlayerStats, Integer> reboundColumn =
                new TableColumn<>("REB");

        reboundColumn.setCellValueFactory(
            new PropertyValueFactory<>("rebounds")
        );

        TableColumn<PlayerStats, Integer> assistColumn =
                new TableColumn<>("AST");

        assistColumn.setCellValueFactory(
            new PropertyValueFactory<>("assists")
        );

        TableColumn<PlayerStats, Integer> stealColumn =
                new TableColumn<>("STL");

        stealColumn.setCellValueFactory(
            new PropertyValueFactory<>("steals")
        );

        TableColumn<PlayerStats, Integer> blockColumn =
                new TableColumn<>("BLK");

        blockColumn.setCellValueFactory(
            new PropertyValueFactory<>("blocks")
        );

        TableColumn<PlayerStats, Double> shootingColumn =
                new TableColumn<>("FG%");

        shootingColumn.setCellValueFactory(
            new PropertyValueFactory<>("shootingPercentage")
        );

        shootingColumn.setCellFactory(column -> new TableCell<PlayerStats, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);

                setText(empty || value == null
                    ? null
                    : String.format("%.1f%%", value));
            }
        });

        statsTable.getColumns().addAll(
            nameColumn,
            pointsColumn,
            reboundColumn,
            assistColumn,
            stealColumn,
            blockColumn,
            shootingColumn
        );

        statsTable.setItems(stats);

        statsTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        // Scoreboard layout
        VBox scoreSection = new VBox(
            10, scoreboard, statusLabel
        );

        scoreSection.setAlignment(Pos.CENTER);

        // Complete page layout
        VBox content = new VBox(
            12,
            heading,
            gameBox,
            scoreSection,
            new Label("Select Player"),
            playerBox,
            new Label("Made Shots"),
            madeShots,
            new Label("Missed Shots"),
            missedShots,
            new Label("Other Statistics"),
            otherStats,
            new Label("Live Player Statistics"),
            statsTable
        );

        content.setPadding(new Insets(25));

        VBox.setVgrow(statsTable, Priority.ALWAYS);

        setCenter(content);
    }

    // Loads all currently active games
    public void refreshGames() {

        Game selected = gameBox.getValue();

        gameBox.getItems().setAll(
            tracker.getActiveGames()
        );

        if (selected != null &&
            gameBox.getItems().contains(selected)) {

            gameBox.setValue(selected);

        } else {
            gameBox.setValue(null);
        }

        selectGame();
    }

    // Loads the players participating in a game
    private void selectGame() {

        Game game = gameBox.getValue();

        playerBox.getItems().clear();
        playerBox.setValue(null);

        if (game == null) {

            scoreboard.setText("0 - 0");
            statusLabel.setText("No game selected");
            stats.clear();

            return;
        }

        playerBox.getItems().addAll(
            game.getHomeTeam().getPlayers()
        );

        playerBox.getItems().addAll(
            game.getAwayTeam().getPlayers()
        );

        for (Player player : playerBox.getItems()) {
            tracker.initializePlayerStats(
                game.getGameId(), player
            );
        }

        refreshDisplay();
    }

    // Records made and missed shots
    private void recordShot(int points, boolean made) {

        try {

            Game game = gameBox.getValue();
            Player player = playerBox.getValue();

            if (game == null || player == null) {
                throw new IllegalArgumentException(
                    "Please select a game and player."
                );
            }

            tracker.recordShot(
                game.getGameId(),
                player,
                points,
                made
            );

            refreshDisplay();

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Records rebounds, assists, steals and blocks
    private void recordStat(String statType) {

        try {

            Game game = gameBox.getValue();
            Player player = playerBox.getValue();

            if (game == null || player == null) {
                throw new IllegalArgumentException(
                    "Please select a game and player."
                );
            }

            tracker.recordStat(
                game.getGameId(),
                player,
                statType
            );

            refreshDisplay();

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Updates the scoreboard and statistics table
    private void refreshDisplay() {

        Game game = gameBox.getValue();

        if (game == null) {
            return;
        }

        scoreboard.setText(
            game.getHomeTeam().getTeamName()
            + "  " + game.getHomeScore()
            + " - " + game.getAwayScore()
            + "  " + game.getAwayTeam().getTeamName()
        );

        statusLabel.setText(
            game.getStatus().toString()
        );

        stats.setAll(
            tracker.getGameStats(game.getGameId())
        );

        statsTable.refresh();
    }

    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
