# Ashesi Basketball Statistics Tracker

## Project Overview

The Ashesi Basketball Statistics Tracker is a Java-based desktop application designed to simplify the recording, management and analysis of basketball game statistics.

The application allows users to register teams and players, schedule basketball games, record statistics during live games and review completed game results through a graphical user interface.

This project was developed as part of the CS213 Object-Oriented Programming course at Ashesi University.

## Project Objectives

- Simplify basketball statistics recording.
- Reduce errors associated with manual scorekeeping.
- Provide real-time score and player performance updates.
- Demonstrate practical applications of Object-Oriented Programming.
- Provide an intuitive graphical user interface.

## Features

### Team Management
- Create and register basketball teams.
- View registered teams.
- Manage team rosters.

### Player Management
- Register players with names, jersey numbers and positions.
- Assign players to teams.
- Prevent duplicate jersey numbers within a team.
- Validate player information.

### Game Management
- Schedule basketball games.
- Select home and away teams.
- Start and finish games.
- Track game status:
  - SCHEDULED
  - IN_PROGRESS
  - FINAL

### Live Statistics
- Record made and missed two-point shots.
- Record made and missed three-point shots.
- Record free throws.
- Record rebounds, assists, steals and blocks.
- Automatically update team scores.
- Calculate field goal percentages.
- Display live player performance.

### Game Results
- Display final scores.
- Identify the winning team.
- Calculate the winning margin.
- Identify the top scorer.
- Display individual player statistics.
- Display play-by-play scoring history.

## Object-Oriented Programming Concepts

### Encapsulation

Class attributes are declared private and accessed through public methods. Input validation protects objects from invalid data.

### Inheritance

The PlayerStats class extends the Player class, demonstrating inheritance and the reuse of player-related functionality.

### Polymorphism

The PlayerStats class overrides inherited methods such as getName(), getJerseyNumber() and getPosition() to provide the associated player's information.

### Abstraction

The StatsTracker class provides methods for managing games, players, teams and statistics while hiding the underlying implementation details from the graphical user interface.

### Composition and Association

Teams contain players, games reference participating teams, and player statistics are associated with individual players.

### Collections

The application uses Java collections, including:

- ArrayList
- List
- HashMap
- Map
- ObservableList

### Exception Handling

The application uses exception handling and input validation to prevent invalid operations and provide meaningful feedback to users.

## Project Structure

```text
Ashesi-Basketball-Stats-Tracker/
|
|-- src/
|   |-- Main.java
|   |-- Player.java
|   |-- PlayerStats.java
|   |-- Team.java
|   |-- Game.java
|   |-- StatsTracker.java
|   |-- TeamController.java
|   |-- PlayerController.java
|   |-- GameController.java
|   |-- LiveStatsController.java
|   |-- ResultsController.java
|   |-- BackendTest.java
|   |-- style.css
|
|-- README.md
|-- .gitignore
```

## Class Responsibilities

| Class | Responsibility |
|---|---|
| Main | Launches the JavaFX application |
| Player | Stores individual player information |
| PlayerStats | Records and calculates player statistics |
| Team | Manages team information and player rosters |
| Game | Manages game scores, status and scoring history |
| StatsTracker | Coordinates the application's backend functionality |
| TeamController | Handles the team management interface |
| PlayerController | Handles the player management interface |
| GameController | Handles game creation and management |
| LiveStatsController | Handles live statistics recording |
| ResultsController | Displays completed game results |
| BackendTest | Tests backend functionality |

## Technologies Used

- Java
- JavaFX
- CSS
- Visual Studio Code
- Git
- GitHub

## Installation and Setup

### Requirements

- Java Development Kit (JDK) 17 or compatible version
- JavaFX SDK 17
- Visual Studio Code
- Extension Pack for Java

### Running the Application

1. Clone or download the GitHub repository.
2. Open the project in Visual Studio Code.
3. Download and extract the JavaFX SDK.
4. Add the JavaFX JAR files to the project's referenced libraries.
5. Configure the JavaFX module path in the launch configuration.

Example VM arguments for Windows:

```text
--module-path "C:/javafx-sdk-17.0.21/lib" --add-modules javafx.controls,javafx.fxml
```

6. Open Main.java.
7. Run the application.

Note: The JavaFX module path must match the SDK installation location on your computer.

## How to Use the Application

1. Navigate to the Teams tab and create two teams.
2. Navigate to the Players tab and register players.
3. Assign each player to a team.
4. Navigate to the Games tab and create a game.
5. Select the game and start it.
6. Navigate to Live Statistics.
7. Select the active game and record player statistics.
8. Return to the Games tab and finish the game.
9. Navigate to Results to review the final score and player performance.

## Testing

The application has undergone backend and graphical user interface testing.

Testing includes:

- Team registration
- Player registration
- Input validation
- Duplicate jersey number validation
- Game creation
- Game lifecycle management
- Score calculations
- Shooting percentage calculations
- Player statistics recording
- Winner determination
- Top scorer identification
- Runtime polymorphism

## Current Limitations

- Data is currently stored in memory and is lost when the application closes.
- Statistics must be entered manually.
- The application currently operates as a standalone desktop application.
- Play-by-play history primarily records scoring events.

## Future Improvements

- Persistent database integration using MySQL.
- Exporting game statistics to CSV or PDF.
- Historical player performance analysis.
- Season statistics and leaderboards.
- Team performance comparisons.
- User authentication.
- Improved statistical visualizations.

## Development Team

- Sean Aryee
- Matilda
- Prince
- Antipas

## Academic Information

Institution: Ashesi University

Course: CS213 - Object-Oriented Programming

Academic Year: 2026/2027

## Conclusion

The Ashesi Basketball Statistics Tracker demonstrates how Object-Oriented Programming principles can be applied to solve a practical sports management problem.

By combining Java, JavaFX, collections, exception handling and object-oriented design, the application provides a functional platform for managing basketball games and recording player performance.
