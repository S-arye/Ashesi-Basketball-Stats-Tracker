
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

public class GameController extends BorderPane {

    private StatsTracker tracker;

    private TextField gameIdField;
    private ComboBox<Team> homeTeamBox;
    private ComboBox<Team> awayTeamBox;
    private DatePicker datePicker;

    private TableView<Game> gameTable;

    private ObservableList<Game> games =
            FXCollections.observableArrayList();

    public GameController(ObservableList<Team> teams,
                          StatsTracker tracker) {

        this.tracker = tracker;

        Label heading = new Label("Game Management");
        heading.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        // Game registration fields
        gameIdField = new TextField();
        gameIdField.setPromptText("Enter game ID");

        homeTeamBox = new ComboBox<>();
        homeTeamBox.setItems(teams);
        homeTeamBox.setPromptText("Select home team");

        awayTeamBox = new ComboBox<>();
        awayTeamBox.setItems(teams);
        awayTeamBox.setPromptText("Select away team");

        datePicker = new DatePicker(LocalDate.now());

        // Buttons
        Button createButton = new Button("Create Game");
        createButton.setOnAction(e -> createGame());

        Button startButton = new Button("Start Game");
        startButton.setOnAction(e -> startGame());

        Button finishButton = new Button("Finish Game");
        finishButton.setOnAction(e -> finishGame());

        // Registration form
        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(15);

        form.add(new Label("Game ID"), 0, 0);
        form.add(gameIdField, 1, 0);

        form.add(new Label("Home Team"), 0, 1);
        form.add(homeTeamBox, 1, 1);

        form.add(new Label("Away Team"), 0, 2);
        form.add(awayTeamBox, 1, 2);

        form.add(new Label("Game Date"), 0, 3);
        form.add(datePicker, 1, 3);

        form.add(createButton, 1, 4);

        // Games table
        gameTable = new TableView<>();

        TableColumn<Game, String> idColumn =
                new TableColumn<>("Game ID");

        idColumn.setCellValueFactory(
            new PropertyValueFactory<>("gameId")
        );

        TableColumn<Game, String> homeColumn =
                new TableColumn<>("Home Team");

        homeColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getHomeTeam().getTeamName()
            )
        );

        TableColumn<Game, String> awayColumn =
                new TableColumn<>("Away Team");

        awayColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getAwayTeam().getTeamName()
            )
        );

        TableColumn<Game, LocalDate> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(
            new PropertyValueFactory<>("date")
        );

        TableColumn<Game, String> scoreColumn =
                new TableColumn<>("Score");

        scoreColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getHomeScore() + " - " +
                data.getValue().getAwayScore()
            )
        );

        TableColumn<Game, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getStatus().toString()
            )
        );

        gameTable.getColumns().add(idColumn);
        gameTable.getColumns().add(homeColumn);
        gameTable.getColumns().add(awayColumn);
        gameTable.getColumns().add(dateColumn);
        gameTable.getColumns().add(scoreColumn);
        gameTable.getColumns().add(statusColumn);

        gameTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        gameTable.setItems(games);

        HBox actions = new HBox(
            15, startButton, finishButton
        );

        // Page layout
        VBox content = new VBox(
            20,
            heading,
            new Label("Schedule a new basketball game"),
            form,
            new Label("Registered Games"),
            gameTable,
            actions
        );

        content.setPadding(new Insets(30));

        VBox.setVgrow(gameTable, Priority.ALWAYS);

        setCenter(content);
    }

    // Creates a new game
    private void createGame() {

        try {

            String gameId = gameIdField.getText().trim();

            Team homeTeam = homeTeamBox.getValue();
            Team awayTeam = awayTeamBox.getValue();

            LocalDate date = datePicker.getValue();

            Game game = new Game(
                gameId,
                homeTeam,
                awayTeam,
                date
            );

            tracker.addGame(game);

            refreshGames();

            gameIdField.clear();
            homeTeamBox.setValue(null);
            awayTeamBox.setValue(null);
            datePicker.setValue(LocalDate.now());

        } catch (IllegalArgumentException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Starts the selected game
    private void startGame() {

        try {

            Game selectedGame =
                gameTable.getSelectionModel().getSelectedItem();

            if (selectedGame == null) {
                throw new IllegalArgumentException(
                    "Please select a game."
                );
            }

            tracker.startGame(selectedGame.getGameId());

            refreshGames();

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Finishes the selected game
    private void finishGame() {

        try {

            Game selectedGame =
                gameTable.getSelectionModel().getSelectedItem();

            if (selectedGame == null) {
                throw new IllegalArgumentException(
                    "Please select a game."
                );
            }

            tracker.finishGame(selectedGame.getGameId());

            refreshGames();

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Refreshes the games table
    public void refreshGames() {

        games.setAll(tracker.getGames());

        gameTable.refresh();
    }

    // Displays error messages
    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Game Management");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
