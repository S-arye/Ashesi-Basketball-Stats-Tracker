import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class ResultsController extends BorderPane {

    private StatsTracker tracker;

    private ComboBox<Game> gameBox;

    private Label scoreboard;
    private Label winnerLabel;
    private Label topScorerLabel;
    private Label gameDetails;

    private TableView<PlayerStats> statsTable;
    private ListView<String> playByPlay;

    public ResultsController(StatsTracker tracker) {

        this.tracker = tracker;

        // Page heading
        Label heading = new Label("Game Results");
        heading.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        // Completed game selection
        gameBox = new ComboBox<>();
        gameBox.setPromptText("Select a completed game");
        gameBox.setPrefWidth(350);
        gameBox.setOnAction(e -> displayResults());

        // Final scoreboard
        scoreboard = new Label("0 - 0");
        scoreboard.setStyle(
            "-fx-font-size: 36px; -fx-font-weight: bold;"
        );

        winnerLabel = new Label("No game selected");

        winnerLabel.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        gameDetails = new Label("");

        VBox scoreSection = new VBox(
            8, gameDetails, scoreboard, winnerLabel
        );

        scoreSection.setAlignment(Pos.CENTER);

        // Top scorer
        topScorerLabel = new Label("Top Scorer: N/A");

        topScorerLabel.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        // Player statistics table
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

        shootingColumn.setCellFactory(column ->
            new TableCell<PlayerStats, Double>() {

                @Override
                protected void updateItem(
                    Double value, boolean empty
                ) {
                    super.updateItem(value, empty);

                    setText(empty || value == null
                        ? null
                        : String.format("%.1f%%", value));
                }
            }
        );

        statsTable.getColumns().addAll(
            nameColumn,
            pointsColumn,
            reboundColumn,
            assistColumn,
            stealColumn,
            blockColumn,
            shootingColumn
        );

        statsTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        statsTable.setPrefHeight(220);

        // Play-by-play history
        playByPlay = new ListView<>();
        playByPlay.setPrefHeight(180);

        // Complete page layout
        VBox content = new VBox(
            15,
            heading,
            gameBox,
            scoreSection,
            new Separator(),
            topScorerLabel,
            new Label("Player Performance"),
            statsTable,
            new Label("Play-by-Play History"),
            playByPlay
        );

        content.setPadding(new Insets(25));

        VBox.setVgrow(statsTable, Priority.ALWAYS);
        VBox.setVgrow(playByPlay, Priority.ALWAYS);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        setCenter(scrollPane);
    }

    // Loads completed games
    public void refreshGames() {

        Game selected = gameBox.getValue();

        gameBox.getItems().setAll(
            tracker.getFinishedGames()
        );

        if (selected != null &&
            gameBox.getItems().contains(selected)) {

            gameBox.setValue(selected);

        } else {
            gameBox.setValue(null);
        }

        displayResults();
    }

    // Displays the selected game's results
    private void displayResults() {

        Game game = gameBox.getValue();

        if (game == null) {

            scoreboard.setText("0 - 0");
            winnerLabel.setText("No game selected");
            topScorerLabel.setText("Top Scorer: N/A");
            gameDetails.setText("");

            statsTable.getItems().clear();
            playByPlay.getItems().clear();

            return;
        }

        // Display game information
        gameDetails.setText(
            "Game ID: " + game.getGameId()
            + " | Date: " + game.getDate()
            + " | FINAL"
        );

        // Display final score
        scoreboard.setText(
            game.getHomeTeam().getTeamName()
            + "  " + game.getHomeScore()
            + " - " + game.getAwayScore()
            + "  " + game.getAwayTeam().getTeamName()
        );

        // Determine the winner
        if (game.isTie()) {

            winnerLabel.setText("Game ended in a tie");

        } else {

            winnerLabel.setText(
                game.getWinner().getTeamName()
                + " wins by "
                + game.getMargin()
                + (game.getMargin() == 1 ? " point" : " points")
            );
        }

        // Display top scorer
        PlayerStats topScorer =
                tracker.getTopScorer(game.getGameId());

        if (topScorer != null) {

            topScorerLabel.setText(
                "Top Scorer: "
                + topScorer.getName()
                + " | "
                + topScorer.getPoints()
                + " PTS"
            );

        } else {

            topScorerLabel.setText("Top Scorer: N/A");
        }

        // Display individual player statistics
        statsTable.setItems(
            FXCollections.observableArrayList(
                tracker.getGameStats(game.getGameId())
            )
        );

        statsTable.refresh();

        // Display play-by-play history
        playByPlay.getItems().setAll(
            game.getPlayByPlay()
        );
    }
}