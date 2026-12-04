
# Ashesi Basketball Statistics Tracker

**Course:** CS213 – Object-Oriented Programming  
**Institution:** Ashesi University  
**Project Type:** Group Software Development Project

---

## 1. Project Overview

The Ashesi Basketball Statistics Tracker is a Java desktop application designed to simplify the recording, management and analysis of basketball statistics for practice sessions and competitive games.

The application replaces manual record-keeping with a centralized system for managing basketball teams, players, games and performance statistics.

The system combines object-oriented programming, a JavaFX graphical user interface and an SQLite relational database. Records are stored locally and restored whenever the application is reopened.

## 2. Team Members

- Sean Aryee
- Prince
- Antipas
- Matilda

The group collaborated on system design, backend development, database integration, graphical user interface development, testing and documentation.

## 3. Project Objectives

- Provide a centralized system for registering basketball teams and players.
- Schedule basketball games and manage their lifecycle.
- Record individual player performance during games.
- Automatically update team scores.
- Display completed game results and scoring history.
- Calculate cumulative player statistics.
- Generate player leaderboards and team standings.
- Preserve records between application sessions.
- Demonstrate the practical application of object-oriented programming principles.

## 4. Application Features

### 4.1 Team Management

- Register new basketball teams.
- Display registered teams.
- Prevent duplicate team names.
- Store team information permanently.

### 4.2 Player Management

- Register basketball players.
- Assign players to registered teams.
- Record player names, jersey numbers and positions.
- Prevent duplicate jersey numbers within the same team.
- Display registered players and their respective teams.

### 4.3 Game Management

- Schedule basketball games.
- Assign home and away teams.
- Select game dates.
- Start and finish games.
- Display game scores and current status.
- Prevent duplicate game IDs.
- Prevent a team from playing against itself.

Each game has one of three possible states:

- SCHEDULED
- IN_PROGRESS
- FINAL

### 4.4 Live Statistics

The live statistics module allows users to record:

- Made two-point shots.
- Missed two-point shots.
- Made three-point shots.
- Missed three-point shots.
- Made free throws.
- Missed free throws.
- Rebounds.
- Assists.
- Steals.
- Blocks.

The scoreboard automatically updates when a successful shot is recorded.

Statistics can only be recorded while a game is in progress.

### 4.5 Game Results

The results module allows users to review completed games, including:

- Final scores.
- Winning team.
- Winning margin.
- Top scorer.
- Individual player performance.
- Field goal percentages.
- Available play-by-play history.

### 4.6 Overall Statistics

The overall statistics module provides cumulative performance analysis across completed games.

The player leaderboard displays:

- Games played (GP).
- Total points (PTS).
- Points per game (PPG).
- Rebounds (REB).
- Assists (AST).
- Steals (STL).
- Blocks (BLK).
- Field goal percentage (FG%).
- Three-point percentage (3P%).
- Free-throw percentage (FT%).

The team standings display:

- Games played.
- Wins.
- Losses.
- Ties.
- Points scored.
- Points conceded.
- Point differential.
- Win percentage.

## 5. Technologies Used

| Technology | Purpose |
| --- | --- |
| Java 17 | Core programming language |
| JavaFX 17 | Graphical user interface |
| CSS | Application styling |
| SQLite | Local relational database |
| SQLite JDBC | Java database connectivity |
| Visual Studio Code | Development environment |
| Git | Version control |
| GitHub | Team collaboration and repository management |
| PowerShell | Automated compilation and execution |

## 6. Installation and Execution

### 6.1 System Requirements

Before running the application, ensure that the following are installed:

- Java Development Kit (JDK) 17.
- JavaFX SDK 17.
- Visual Studio Code (recommended).
- Extension Pack for Java in Visual Studio Code.
- Git (optional).

Java can be downloaded from:

https://adoptium.net/

JavaFX can be downloaded from:

https://gluonhq.com/products/javafx/

The SQLite JDBC driver is already included in the project's `lib` directory.

A separate SQLite installation or database server is not required.

### 6.2 Verify Java Installation

Open a terminal and execute:

```shell
java -version
javac -version
```

Ensure that Java and the Java compiler are installed and accessible.

### 6.3 Obtain the Project

Clone the GitHub repository using its clone URL or download the repository as a ZIP file and extract it.

Open the `Ashesi-Basketball-Stats-Tracker` folder directly in Visual Studio Code.

Do not open the parent directory containing the repository.

### 6.4 Option A: Run Using PowerShell (Recommended for Windows)

The project includes a PowerShell script named `run.ps1` that automatically compiles and launches the application.

Open a terminal inside the repository and execute:

```powershell
powershell -ExecutionPolicy Bypass -File ".\run.ps1" -JavaFXPath "C:\path\to\javafx-sdk"
```

Replace `C:\path\to\javafx-sdk` with the actual location of your JavaFX SDK.

For example:

```powershell
powershell -ExecutionPolicy Bypass -File ".\run.ps1" -JavaFXPath "C:\javafx-sdk-17.0.21"
```

The script automatically:

1. Checks the JavaFX SDK location.
2. Checks the required SQLite JDBC dependency.
3. Compiles the Java source files.
4. Creates the output directory if necessary.
5. Copies the CSS stylesheet.
6. Launches the application.

### 6.5 Option B: Run Main.java Using Visual Studio Code

The repository includes a `.vscode` directory containing the Java project and launch configurations.

To run the application:

1. Open Visual Studio Code.
2. Select File > Open Folder.
3. Open the project repository.
4. Install the Extension Pack for Java if necessary.
5. Open `.vscode/settings.json`.
6. Update the JavaFX library path to match your installation.
7. Open `.vscode/launch.json`.
8. Update the JavaFX module path to match your installation.
9. Save both configuration files.
10. Open `src/Main.java`.
11. Press F5.
12. Select Ashesi Basketball Statistics Tracker if prompted.

The default JavaFX SDK path used during development is:

```text
C:/javafx-sdk-17.0.21/lib
```

This path must be changed if JavaFX is installed in a different location.

If Visual Studio Code reports unresolved JavaFX imports, verify the configured paths and reload the Java workspace.

If the CSS resource is missing, use the PowerShell launch script to compile the project and copy the stylesheet.

### 6.6 Option C: Run on macOS or Linux

Open a terminal inside the repository.

Replace the example JavaFX SDK path with your actual installation path.

```bash
JAVAFX_LIB="/path/to/javafx-sdk/lib"

mkdir -p bin

javac --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml -cp 'lib/*' -d bin src/*.java

cp src/style.css bin/style.css

java --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml -cp 'bin:lib/*' Main
```

The application was developed and verified on Windows. The macOS and Linux commands are provided for cross-platform compatibility but have not been independently tested.

### 6.7 Database Initialization

The application automatically creates an SQLite database named:

```text
basketball.db
```

The database and required tables are initialized when the application starts.

If the database already exists, previously saved records are restored automatically.

A fresh installation starts with an empty database.

The application should be launched from the repository root to ensure that the same database is used consistently.

## 7. User Guide

### Step 1: Register Teams

Navigate to the Teams tab and create at least two basketball teams.

### Step 2: Register Players

Navigate to the Players tab.

Enter each player's name, jersey number and position, then assign the player to a registered team.

### Step 3: Create a Game

Navigate to the Games tab.

Enter a unique game ID, select the home team, away team and game date, then click Create Game.

### Step 4: Start the Game

Select the registered game and click Start Game.

The game status changes from SCHEDULED to IN_PROGRESS.

### Step 5: Record Live Statistics

Navigate to the Live Statistics tab.

Select the active game and a player.

Use the available buttons to record successful shots, missed shots and other basketball statistics.

### Step 6: Finish the Game

Return to the Games tab.

Select the active game and click Finish Game.

The game status changes to FINAL.

### Step 7: Review Game Results

Navigate to the Results tab and select the completed game.

The application displays the final score, player statistics and available scoring history.

### Step 8: Review Overall Statistics

Navigate to the Overall Statistics tab to view cumulative player performance and team standings.

## 8. System Architecture

The application separates its responsibilities into four main layers:

### Presentation Layer

Responsible for displaying the graphical user interface and receiving user input.

### Business Logic Layer

Responsible for validation, game management, statistics processing and coordination between the graphical interface and database.

### Model Layer

Responsible for representing basketball players, teams, games and player statistics as Java objects.

### Persistence Layer

Responsible for storing and retrieving application records using SQLite and JDBC.

```mermaid
flowchart TD
    A[Main / JavaFX] --> B[GUI Controllers]
    B --> C[StatsTracker]
    C --> D[Domain Models]
    C --> E[DatabaseManager]
    E --> F[(SQLite Database)]
```

### 8.1 Main Application Classes

| Class | Responsibility |
| --- | --- |
| Main | Launches the JavaFX application and initializes the application tabs. |
| Player | Represents a basketball player's identity and position. |
| PlayerStats | Extends Player and manages individual game statistics. |
| Team | Represents a basketball team and its player roster. |
| Game | Manages game information, scores, status and history. |
| StatsTracker | Coordinates application operations and business logic. |
| DatabaseManager | Handles database initialization, storage and retrieval. |
| TeamController | Manages the team registration interface. |
| PlayerController | Manages the player registration interface. |
| GameController | Manages game scheduling and lifecycle operations. |
| LiveStatsController | Handles live basketball statistics entry. |
| ResultsController | Displays completed game results. |
| OverallStatsController | Calculates and displays cumulative statistics. |

The application contains 13 main application classes, excluding development testing classes and nested helper classes.

### 8.2 UML Class Diagram

The repository contains the initial and updated UML class diagrams.

The initial UML represents the proposed system design.

The updated UML represents the final application architecture, including database integration, graphical user interface controllers and inheritance relationships.

The Java source files are the authoritative representation of the implemented system.

## 9. Object-Oriented Programming Concepts

### 9.1 Encapsulation

Encapsulation is implemented by declaring class attributes private and providing controlled access through public methods.

For example, the Game class stores its scores privately and provides methods for updating them.

```java
private int homeScore;
private int awayScore;
```

The scores are updated through controlled operations:

```java
game.addHomePoints(2);
game.addAwayPoints(3);
```

This prevents unrestricted modification of the game state and allows validation to be performed before updating scores.

Collection getters also return copies of internal lists to prevent direct structural modification.

### 9.2 Inheritance

Inheritance allows one class to acquire the characteristics and behavior of another class.

The PlayerStats class extends the Player class:

```java
public class PlayerStats extends Player {
    // Player performance statistics
}
```

This allows PlayerStats objects to be treated as Player objects while providing additional basketball statistics functionality.

The Main class also extends JavaFX's Application class:

```java
public class Main extends Application {
    // Application initialization
}
```

The six graphical interface controllers extend JavaFX's BorderPane class.

### 9.3 Polymorphism

Polymorphism allows objects of different types to be accessed through a common parent type.

A PlayerStats object can be referenced using the Player type.

For example, given an existing PlayerStats object named `stats`:

```java
Player playerReference = stats;

System.out.println(playerReference.getName());
```

Although the reference is declared as Player, Java executes the overridden method belonging to PlayerStats.

This demonstrates runtime polymorphism.

### 9.4 Method Overriding

PlayerStats overrides inherited methods from Player, including:

- getName()
- getJerseyNumber()
- getPosition()
- toString()

Method overriding allows a subclass to provide its own implementation of inherited behavior.

### 9.5 Abstraction

Abstraction is achieved by exposing high-level operations while hiding unnecessary implementation details.

For example:

```java
tracker.recordShot(gameId, player, 3, true);
```

The graphical interface does not need to know how the application:

- Validates the game.
- Checks player eligibility.
- Updates shooting statistics.
- Updates the team score.
- Saves the changes to SQLite.

These responsibilities are handled internally by StatsTracker and DatabaseManager.

### 9.6 Constructor Overloading

The Game class provides different constructors for creating new games and reconstructing previously saved games.

A new game requires its game ID, participating teams and date.

A previously saved game can additionally be reconstructed using its existing scores, status and play-by-play history.

This demonstrates constructor overloading.

### 9.7 Association

Association describes relationships between independent objects.

A Game object references two Team objects:

- Home team.
- Away team.

A PlayerStats object also references the Player whose performance it represents.

### 9.8 Aggregation

Aggregation is demonstrated through the relationship between Team and Player.

A Team maintains a collection of Player objects.

Players are represented as independent objects that can be associated with a team.

StatsTracker also maintains collections of players, teams and games.

### 9.9 Collections

The application uses Java collections to manage multiple objects efficiently.

Collections used include:

- ArrayList
- List
- Map
- ObservableList

For example:

```java
private List<Player> players;
private List<Team> teams;
private List<Game> games;
private Map<String, List<PlayerStats>> gameStats;
```

The Map associates unique game IDs with their corresponding player statistics.

ObservableList allows JavaFX interface components to display and respond to changes in application collections.

### 9.10 Enumerations

The Game class uses an enumeration to represent valid game states.

```java
public enum Status {
    SCHEDULED,
    IN_PROGRESS,
    FINAL
}
```

This restricts game status to predefined values and improves the reliability of game management operations.

### 9.11 Exception Handling

The application uses exception handling to manage invalid inputs, invalid operations and database failures.

Examples include:

- Empty team names.
- Duplicate teams.
- Duplicate game IDs.
- Invalid jersey numbers.
- Missing player or game selections.
- Invalid game states.
- Database operation failures.

Graphical alerts inform users when an operation cannot be completed.

Game lifecycle and statistics updates use temporary copies before committing changes to the database. Original in-memory objects are updated after successful database storage.

This approach reduces inconsistencies between application memory and persistent storage when database operations fail.

## 10. Database Design

The application uses SQLite as its relational database management system.

Database communication is performed using Java Database Connectivity (JDBC).

The database consists of five main tables.

### 10.1 teams

Stores registered basketball teams.

| Column | Description |
| --- | --- |
| team_id | Unique team identifier |
| team_name | Unique team name |

### 10.2 players

Stores registered basketball players.

| Column | Description |
| --- | --- |
| player_id | Unique player identifier |
| name | Player name |
| jersey_number | Player jersey number |
| position | Basketball position |
| team_id | Associated team identifier |

### 10.3 games

Stores basketball game information.

| Column | Description |
| --- | --- |
| game_id | Unique game identifier |
| home_team_id | Home team identifier |
| away_team_id | Away team identifier |
| game_date | Scheduled game date |
| home_score | Home team score |
| away_score | Away team score |
| status | Current game status |

### 10.4 player_stats

Stores individual player performance for each game.

| Column | Description |
| --- | --- |
| stat_id | Unique statistics identifier |
| game_id | Associated game |
| player_id | Associated player |
| two_point_made | Successful two-point shots |
| two_point_attempted | Attempted two-point shots |
| three_point_made | Successful three-point shots |
| three_point_attempted | Attempted three-point shots |
| free_throw_made | Successful free throws |
| free_throw_attempted | Attempted free throws |
| rebounds | Total rebounds |
| assists | Total assists |
| steals | Total steals |
| blocks | Total blocks |

### 10.5 play_by_play

Stores recorded game history.

| Column | Description |
| --- | --- |
| event_id | Unique event identifier |
| game_id | Associated game |
| event_description | Description of the recorded event |

### 10.6 Database Relationships

- One team can have multiple players.
- One team can participate in multiple games.
- One game can contain multiple player statistics records.
- One player can have statistics across multiple games.
- One game can contain multiple history entries.

### 10.7 Database Integrity

Database integrity is maintained through:

- Primary keys.
- Foreign keys.
- Unique constraints.
- Input validation.
- Database transactions.

Game updates use database transactions to store related scores, player statistics and history together.

## 11. Statistical Calculations

### Total Points

```text
PTS = (2 × Two-Point Shots Made)
    + (3 × Three-Point Shots Made)
    + Free Throws Made
```

### Field Goal Percentage

```text
FG% = (Total Field Goals Made / Total Field Goals Attempted) × 100
```

Free throws are excluded from field goal percentage.

### Three-Point Percentage

```text
3P% = (Three-Point Shots Made / Three-Point Shots Attempted) × 100
```

### Free-Throw Percentage

```text
FT% = (Free Throws Made / Free Throws Attempted) × 100
```

### Points Per Game

```text
PPG = Total Points / Games Played
```

### Win Percentage

```text
Win% = (Total Wins / Completed Games) × 100
```

### Point Differential

```text
DIFF = Points Scored - Points Conceded
```

The application handles zero attempts and zero counted games by displaying zero instead of dividing by zero.

Cumulative shooting percentages are calculated using total successful shots and total attempts rather than averaging individual game percentages.

Overall statistics are calculated using completed games.

## 12. Project Structure

```text
Ashesi-Basketball-Stats-Tracker/
│
├── .vscode/
│   ├── launch.json
│   └── settings.json
│
├── lib/
│   └── sqlite-jdbc-3.54.1.0.jar
│
├── src/
│   ├── Main.java
│   ├── Player.java
│   ├── PlayerStats.java
│   ├── Team.java
│   ├── Game.java
│   ├── StatsTracker.java
│   ├── DatabaseManager.java
│   ├── TeamController.java
│   ├── PlayerController.java
│   ├── GameController.java
│   ├── LiveStatsController.java
│   ├── ResultsController.java
│   ├── OverallStatsController.java
│   ├── BackendTest.java
│   ├── DatabaseTest.java
│   └── style.css
│
├── .gitignore
├── run.ps1
└── README.md
```

The initial and updated UML diagrams are also included in the repository.

The following files and directories are generated locally:

- bin/
- basketball.db

Compiled Java files and local database files are intended to be excluded from version control using `.gitignore`.

## 13. Testing and Validation

The application was tested throughout development to verify backend functionality, graphical interface operations and database persistence.

### Backend Testing

Backend testing included:

- Team creation.
- Player creation.
- Player registration.
- Game creation.
- Game lifecycle management.
- Statistics calculations.
- Runtime polymorphism.

### Database Testing

Database testing included:

- Database initialization.
- Table creation.
- Saving teams.
- Saving players.
- Saving games.
- Saving player statistics.
- Saving game history.
- Retrieving previously stored records.

### Graphical Interface Testing

Graphical interface testing included:

- Application startup.
- Navigation between all six tabs.
- Displaying registered teams.
- Displaying registered players.
- Displaying stored games.
- Displaying overall statistics.

### Testing Summary

| Test | Status |
| --- | --- |
| Backend operations | Passed during development |
| Runtime polymorphism | Passed during development |
| SQLite database initialization | Passed |
| Database storage and retrieval | Passed during development |
| Windows PowerShell launch | Passed |
| Visual Studio Code launch | Passed |
| Six-tab navigation | Passed |
| Previously saved data restoration | Passed |
| Overall statistics for a completed sample game | Passed |
| New writes following final error-handling changes | Final verification pending |
| Simulated database failure testing | Not independently verified |
| Multi-game aggregate testing | Not independently verified |

The BackendTest.java and DatabaseTest.java files are development testing programs.

Database-writing tests should be executed using a disposable database or separate working directory to prevent test records from being added to actual application data.

## 14. Application Interface

The application uses a consistent dark navy and orange visual theme.

The graphical interface consists of six main screens:

1. Team Management
2. Player Management
3. Game Management
4. Live Statistics
5. Game Results
6. Overall Statistics

The interface uses JavaFX components including:

- Labels.
- Buttons.
- Text fields.
- Combo boxes.
- Date pickers.
- Tables.
- Tabs.
- Scroll panes.
- Alert dialogs.

The application stylesheet is maintained separately in `style.css`, allowing interface styling to be managed independently of business logic.

## 15. Limitations and Future Improvements

### Current Limitations

- Basketball statistics must be entered manually.
- The application does not automatically detect basketball events.
- The database is stored locally.
- The system does not currently support cloud synchronization.
- Multiple users cannot simultaneously share the same live database through the application.
- The application does not currently include user authentication.
- Games played in the player leaderboard are based on recorded statistics entries rather than verified playing time.
- Play-by-play history does not provide a comprehensive timestamped record of every basketball event.
- The application does not currently provide a dedicated undo feature for incorrectly recorded statistics.
- A legacy in-memory player-registration method remains for compatibility with earlier development tests.

### Future Improvements

Potential improvements include:

- User authentication and role-based access control.
- Cloud database integration.
- Multi-user collaboration.
- Real-time synchronization.
- Undo and correction functionality.
- Exporting statistics as PDF or CSV reports.
- Advanced player performance analytics.
- Interactive performance charts.
- Player participation and minutes-played tracking.
- Automated basketball event detection.
- More comprehensive automated testing.
- Mobile application development.



## Sample Data and Demonstration

When the application is launched for the first time, SQLite
automatically creates an empty database. The following sample
data can be used to demonstrate and test the system.

### 1. Register Teams

| Team Name |
|-----------|
| Ashesi Eagles |
| Ashesi Titans |

### 2. Register Players

| Player Name | Jersey Number | Position | Team |
|-------------|---------------|----------|------|
| Anthony | 5 | Shooting Guard | Ashesi Eagles |
| Jason | 8 | Small Forward | Ashesi Eagles |
| Daniel | 15 | Center | Ashesi Eagles |
| Kyrie | 11 | Point Guard | Ashesi Titans |
| Kevin | 7 | Power Forward | Ashesi Titans |
| James | 23 | Small Forward | Ashesi Titans |

### 3. Schedule a Game

| Field | Sample Value |
|-------|--------------|
| Game ID | G001 |
| Home Team | Ashesi Eagles |
| Away Team | Ashesi Titans |
| Game Date | 2026-12-04 |

After creating the game, select it from the registered games
table and click **Start Game**.

### 4. Record Live Statistics

Navigate to the **Live Statistics** tab, select the active
game and record the following events:

| Player | Event | Number of Times |
|--------|-------|-----------------|
| Anthony | Made 2PT | 3 |
| Anthony | Made 3PT | 2 |
| Anthony | Missed 3PT | 1 |
| Anthony | Rebound | 4 |
| Anthony | Assist | 2 |
| Jason | Made 2PT | 2 |
| Daniel | Made Free Throw | 2 |
| Daniel | Block | 3 |
| Kyrie | Made 3PT | 3 |
| Kyrie | Made 2PT | 2 |
| Kyrie | Assist | 5 |
| Kevin | Made 2PT | 1 |
| Kevin | Rebound | 6 |
| James | Made Free Throw | 2 |
| James | Steal | 2 |

### 5. Expected Game Results

After recording the sample statistics, return to the
**Games** tab and click **Finish Game**.

The expected results are:

| Category | Expected Result |
|----------|-----------------|
| Home Team | Ashesi Eagles |
| Away Team | Ashesi Titans |
| Home Score | 18 |
| Away Score | 17 |
| Winner | Ashesi Eagles |
| Winning Margin | 1 point |
| Top Scorer | Kyrie |
| Top Scorer Points | 13 |
| Game Status | FINAL |

### 6. Expected Player Statistics

| Player | PTS | REB | AST | STL | BLK |
|--------|-----|-----|-----|-----|-----|
| Anthony | 12 | 4 | 2 | 0 | 0 |
| Jason | 4 | 0 | 0 | 0 | 0 |
| Daniel | 2 | 0 | 0 | 0 | 3 |
| Kyrie | 13 | 0 | 5 | 0 | 0 |
| Kevin | 2 | 6 | 0 | 0 | 0 |
| James | 2 | 0 | 0 | 2 | 0 |

### 7. Expected Team Standings

Navigate to the **Overall Statistics** tab to view the
cumulative player leaderboard and team standings.

| Team | GP | W | L | T | PF | PA | DIFF | Win% |
|------|----|---|---|---|----|----|------|------|
| Ashesi Eagles | 1 | 1 | 0 | 0 | 18 | 17 | +1 | 100% |
| Ashesi Titans | 1 | 0 | 1 | 0 | 17 | 18 | -1 | 0% |

### 8. Verify Database Persistence

To verify that the SQLite database is functioning correctly:

1. Close the application.
2. Launch the application again.
3. Confirm that the registered teams and players are retained.
4. Navigate to the Results tab and select the completed game.
5. Confirm that the scores and player statistics are retained.
6. Check that the Overall Statistics tab displays the saved
   cumulative statistics.

This demonstrates that the application maintains persistent
data between sessions.

## 16. Conclusion

The Ashesi Basketball Statistics Tracker demonstrates the practical application of object-oriented programming to a real-world sports management problem.

Through the integration of Java, JavaFX and SQLite, the application provides a centralized system for registering teams and players, managing basketball games, recording live statistics and analyzing cumulative performance.

The project demonstrates encapsulation, inheritance, polymorphism, abstraction, constructor overloading, method overriding, associations, collections, enumerations, exception handling and database integration.

The application provides a foundation for future development into a more comprehensive basketball performance management system.

---

Developed as part of the CS213 Object-Oriented Programming course at Ashesi University.
