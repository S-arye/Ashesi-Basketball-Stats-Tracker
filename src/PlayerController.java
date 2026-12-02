


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class PlayerController extends BorderPane {

    private TextField nameField;
    private TextField jerseyField;

    private ComboBox<String> positionBox;
    private ComboBox<Team> teamBox;

    private TableView<Player> playerTable;

    private ObservableList<Team> teams;

    private ObservableList<Player> players =
            FXCollections.observableArrayList();

    public PlayerController(ObservableList<Team> teams) {

        this.teams = teams;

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

        playerTable.getColumns().addAll(
            nameColumn,
            jerseyColumn,
            positionColumn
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

        setCenter(content);
    }

    // Registers a new player
    private void addPlayer() {

        try {

            String name = nameField.getText().trim();

            int jerseyNumber = Integer.parseInt(
                jerseyField.getText().trim()
            );

            String position = positionBox.getValue();

            Team selectedTeam = teamBox.getValue();

            // Check that all fields are completed
            if (name.isEmpty() ||
                position == null ||
                selectedTeam == null) {

                throw new IllegalArgumentException(
                    "Please complete all fields."
                );
            }

            // Create a new Player object
            Player player = new Player(
                name,
                jerseyNumber,
                position
            );

            // Add player to the selected team's roster
            selectedTeam.addPlayer(player);

            // Display player in the table
            players.add(player);

            // Clear the form
            nameField.clear();
            jerseyField.clear();
            positionBox.setValue(null);
            teamBox.setValue(null);

        } catch (NumberFormatException ex) {

            showMessage("Please enter a valid jersey number.");

        } catch (IllegalArgumentException ex) {

            showMessage(ex.getMessage());
        }
    }

    // Displays warning messages
    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
