import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;

public class PlayerController extends BorderPane {

    private TextField nameField;
    private TextField jerseyField;

    private ComboBox<String> positionBox;
    private ComboBox<Team> teamBox;

    private TableView<Player> playerTable;

    private ObservableList<Team> teams;
    private StatsTracker tracker;

    private ObservableList<Player> players =
            FXCollections.observableArrayList();

    public PlayerController(ObservableList<Team> teams,
                            StatsTracker tracker) {

        this.teams = teams;
        this.tracker = tracker;

        // Load previously saved players
        players.setAll(tracker.getPlayers());

        // Team selection dropdown
        teamBox = new ComboBox<>();
        teamBox.setItems(teams);
        teamBox.setPromptText("Select a team");

        // Page heading
        Label heading = new Label("Player Management");
        heading.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        // Player name field
        nameField = new TextField();
        nameField.setPromptText("Enter player's name");

        // Jersey number field
        jerseyField = new TextField();
        jerseyField.setPromptText("Enter jersey number");

        // Position dropdown
        positionBox = new ComboBox<>();

        positionBox.getItems().addAll(
            "Point Guard",
            "Shooting Guard",
            "Small Forward",
            "Power Forward",
            "Center"
        );

        positionBox.setPromptText("Select position");

        // Add player button
        Button addButton = new Button("Add Player");
        addButton.setOnAction(e -> addPlayer());

        // Registration form
        VBox form = new VBox(
            10,
            new Label("Player Name"),
            nameField,
            new Label("Jersey Number"),
            jerseyField,
            new Label("Position"),
            positionBox,
            new Label("Team"),
            teamBox,
            addButton
        );

        form.setPadding(new Insets(20));
        form.setMaxWidth(350);

        // Player table
        playerTable = new TableView<>();

        TableColumn<Player, String> nameColumn =
                new TableColumn<>("Player Name");

        nameColumn.setCellValueFactory(
            new PropertyValueFactory<>("name")
        );

        TableColumn<Player, Integer> jerseyColumn =
                new TableColumn<>("Jersey Number");

        jerseyColumn.setCellValueFactory(
            new PropertyValueFactory<>("jerseyNumber")
        );

        TableColumn<Player, String> positionColumn =
                new TableColumn<>("Position");

        positionColumn.setCellValueFactory(
            new PropertyValueFactory<>("position")
        );

        // Display each player's team
        TableColumn<Player, String> teamColumn =
                new TableColumn<>("Team");

        teamColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                findPlayerTeam(data.getValue())
            )
        );

        playerTable.getColumns().add(nameColumn);
        playerTable.getColumns().add(jerseyColumn);
        playerTable.getColumns().add(positionColumn);
        playerTable.getColumns().add(teamColumn);

        playerTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        playerTable.setItems(players);

        // Arrange the page
        VBox content = new VBox(
            20,
            heading,
            new Label("Register a new player"),
            form,
            new Label("Registered Players"),
            playerTable
        );

        content.setPadding(new Insets(30));

        VBox.setVgrow(playerTable, Priority.ALWAYS);

        setCenter(content);
    }

    // Registers and permanently saves a new player
    private void addPlayer() {

        try {

            String name = nameField.getText().trim();

            String position = positionBox.getValue();

            Team selectedTeam = teamBox.getValue();

            // Validate the form
            if (name.isEmpty() ||
                jerseyField.getText().trim().isEmpty() ||
                position == null ||
                selectedTeam == null) {

                throw new IllegalArgumentException(
                    "Please complete all fields."
                );
            }

            int jerseyNumber = Integer.parseInt(
                jerseyField.getText().trim()
            );

            // Create a new player
            Player player = new Player(
                name,
                jerseyNumber,
                position
            );

            // Register and save the player
            tracker.registerPlayer(player, selectedTeam);

            // Display the player in the table
            players.add(player);

            // Clear the form
            nameField.clear();
            jerseyField.clear();

            positionBox.getSelectionModel()
                       .clearSelection();

            teamBox.getSelectionModel()
                   .clearSelection();

        } catch (NumberFormatException ex) {

            showMessage(
                "Please enter a valid jersey number."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Finds the team a player belongs to
    private String findPlayerTeam(Player player) {

        for (Team team : teams) {

            if (team.hasPlayer(player)) {
                return team.getTeamName();
            }
        }

        return "Unassigned";
    }

    // Displays warning messages
    private void showMessage(String message) {

        Alert alert = new Alert(
            Alert.AlertType.WARNING
        );

        alert.setTitle("Registration Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

