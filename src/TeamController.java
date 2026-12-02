import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class TeamController extends BorderPane {

    private TextField teamNameField;
    private TableView<Team> teamTable;

    // Shared list of teams
    private ObservableList<Team> teams;
    private StatsTracker tracker;

    public TeamController(ObservableList<Team> teams, StatsTracker tracker) {

        this.teams = teams;
        this.tracker = tracker;



        // Page heading
        Label heading = new Label("Team Management");
        heading.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        // Team registration form
        teamNameField = new TextField();
        teamNameField.setPromptText("Enter team name");

        Button addButton = new Button("Create Team");
        addButton.setOnAction(e -> addTeam());

        HBox form = new HBox(
            10,
            teamNameField,
            addButton
        );

        form.setPadding(new Insets(15, 0, 15, 0));

        // Teams table
        teamTable = new TableView<>();

        TableColumn<Team, String> nameColumn =
                new TableColumn<>("Team Name");

        nameColumn.setCellValueFactory(
            new PropertyValueFactory<>("teamName")
        );

        teamTable.getColumns().add(nameColumn);
        teamTable.setItems(teams);

        // Page layout
        VBox content = new VBox(
            20,
            heading,
            new Label("Create a new team"),
            form,
            new Label("Registered Teams"),
            teamTable
        );

        content.setPadding(new Insets(30));

        setCenter(content);
    }

    // Creates a new team
    private void addTeam() {

        try {
            String teamName = teamNameField.getText().trim();

            if (teamName.isEmpty()) {
                throw new IllegalArgumentException(
                    "Please enter a team name."
                );
            }

            // Creating an actual Team object
            Team team = new Team(teamName);
            tracker.addTeam(team);

            
            teams.add(team);

            teamNameField.clear();

        } catch (IllegalArgumentException ex) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

}

