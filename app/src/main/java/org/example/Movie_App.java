package org.example;

import org.example.controller.MovieController;
import org.example.model.Movie;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// The Movie_App class defines the layout of the Application using the JavaFX Library
public class Movie_App extends Application {

    private BorderPane root;
    private MovieController controller;

    private TableView<Movie> movieTable;
    private ComboBox<String> filterOptions;
    private TextField searchField;
    private Label statusLabel;

    // start method is standard for JavaFX applications and launches the program
    @Override
    public void start(Stage stage) {

        stage.setTitle("Movie Database Manager");

        // If the program isn't connected to a MongoDB database, an error message is shown.
        try {
            controller = new MovieController();

        } catch (Exception e) {

            showError(
                "MongoDB Connection Error",
                "Application is not connected to MongoDB.\n\n" +
                "Please configure the MONGODB_URI environment variable " +
                "and restart the application."
            );
        }

        root = createMainLayout();

        Scene scene = new Scene(root, 1000, 650);

        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> {
            if (controller != null) {
                controller.close();
            }
        });
    }

    // createMainLayout organizes the Main view, Sidebar, and Browsing sections of the application
    private BorderPane createMainLayout() {

        BorderPane layout = new BorderPane();

        layout.setTop(createHeader());
        layout.setLeft(createSidebar());
        layout.setCenter(createBrowseMoviesView());

        return layout;
    }

    // createHeader does as it says
    private HBox createHeader() {

        Label title = new Label("Movie Database Manager");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label database = new Label("Database: sample_mflix");

        HBox header = new HBox(30);
        header.getChildren().addAll(title, database);

        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: #dddddd;");

        return header;
    }

    // createSidebar makes the Browse Movies and Manage Movies buttons function, switches between views/layouts
    private VBox createSidebar() {

        Button browseButton = new Button("Browse Movies");
        Button manageButton = new Button("Manage Movies");

        browseButton.setMaxWidth(Double.MAX_VALUE);
        manageButton.setMaxWidth(Double.MAX_VALUE);

        browseButton.setOnAction(e -> {
            root.setCenter(createBrowseMoviesView());
        });

        manageButton.setOnAction(e -> {
            root.setCenter(createManageMoviesView());
        });

        VBox sidebar = new VBox(15);
        sidebar.getChildren().addAll(browseButton, manageButton);

        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(180);
        sidebar.setStyle("-fx-background-color: #eeeeee;");

        return sidebar;
    }

    // ==============================
    // BROWSE MOVIES VIEW
    // ==============================

    // createBrowseMoviesView handles the "Browse Movies" section of the the application including the search field and filtering options
    private VBox createBrowseMoviesView() {

        Label heading = new Label("Browse Movies");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        filterOptions = new ComboBox<>();

        filterOptions.getItems().addAll(
            "Movie Name",
            "Release Year",
            "Genre",
            "Director",
            "Cast Member",
            "Rating"
        );

        filterOptions.setValue("Movie Name");

        searchField = new TextField();
        searchField.setPromptText("Enter search value...");
        searchField.setPrefWidth(300);

        Button searchButton = new Button("Search");
        Button clearButton = new Button("Clear");

        searchButton.setOnAction(e -> searchMovies());

        clearButton.setOnAction(e -> {
            searchField.clear();
            filterOptions.setValue("Movie Name");
            loadAllMovies();
        });

        HBox searchToolbar = new HBox(10);

        searchToolbar.getChildren().addAll(
            filterOptions,
            searchField,
            searchButton,
            clearButton
        );

        movieTable = createMovieTable();

        statusLabel = new Label("Ready");

        VBox content = new VBox(15);

        content.getChildren().addAll(
            heading,
            searchToolbar,
            movieTable,
            statusLabel
        );

        VBox.setVgrow(movieTable, Priority.ALWAYS);

        content.setPadding(new Insets(20));

        loadAllMovies();

        return content;
    }


    // createMovieTable handles the displaying of data from the "sample_mflix.movies" collection in Browse Movies view
    private TableView<Movie> createMovieTable() {

        TableView<Movie> table = new TableView<>();

        TableColumn<Movie, String> titleColumn =
            new TableColumn<>("Movie Title");

        titleColumn.setCellValueFactory(
            new javafx.scene.control.cell.PropertyValueFactory<>("title")
        );

        TableColumn<Movie, Integer> yearColumn =
            new TableColumn<>("Year");

        yearColumn.setCellValueFactory(data ->
            new ReadOnlyObjectWrapper<>(data.getValue().getYear())
        );

        TableColumn<Movie, String> genreColumn =
            new TableColumn<>("Genres");

        genreColumn.setCellValueFactory(data -> {

            var genres = data.getValue().getGenres();

            String value = genres == null
                ? ""
                : String.join(", ", genres);

            return new ReadOnlyStringWrapper(value);
        });

        TableColumn<Movie, String> directorColumn =
            new TableColumn<>("Directors");

        directorColumn.setCellValueFactory(data -> {

            var directors = data.getValue().getDirectors();

            String value = directors == null
                ? ""
                : String.join(", ", directors);

            return new ReadOnlyStringWrapper(value);
        });

        TableColumn<Movie, String> ratingColumn =
            new TableColumn<>("Rating");

        ratingColumn.setCellValueFactory(data -> {

            Double rating = data.getValue().getRating();

            String value = rating == null
                ? "N/A"
                : String.format("%.1f", rating);

            return new ReadOnlyStringWrapper(value);
        });

        titleColumn.setPrefWidth(260);
        yearColumn.setPrefWidth(80);
        genreColumn.setPrefWidth(220);
        directorColumn.setPrefWidth(220);
        ratingColumn.setPrefWidth(100);

        table.getColumns().addAll(
            titleColumn,
            yearColumn,
            genreColumn,
            directorColumn,
            ratingColumn
        );

        table.setPlaceholder(
            new Label("No movies found.")
        );

        return table;
    }


    // loadAllMovies loads the data for the Browse Movies view
    private void loadAllMovies() {

        if (controller == null) {
            statusLabel.setText("Database connection unavailable.");
            return;
        }

        try {

            var movies = controller.getAllSampleMovies();

            ObservableList<Movie> movieList =
                FXCollections.observableArrayList(movies);

            movieTable.setItems(movieList);

            statusLabel.setText(
                "Displaying " + movies.size() + " movies."
            );

        } catch (Exception e) {

            showError("Unable to Load Movies", e.getMessage());
        }
    }


    // searchMovies uses the selected filter and search prompt to filter the data in Browse Movies view
    private void searchMovies() {

        if (controller == null) {
            showError("Database Error",
                "MongoDB connection is unavailable.");
            return;
        }

        String filterType = filterOptions.getValue();
        String searchValue = searchField.getText();

        try {

            var movies = controller.searchSampleMovies(
                filterType,
                searchValue
            );

            ObservableList<Movie> results =
                FXCollections.observableArrayList(movies);

            movieTable.setItems(results);

            statusLabel.setText(
                "Found " + movies.size() + " matching movies."
            );

        } catch (IllegalArgumentException e) {

            showError("Invalid Search", e.getMessage());

        } catch (Exception e) {

            showError("Search Error", e.getMessage());
        }
    }

    // ==============================
    // MANAGE MOVIES VIEW
    // ==============================

    // createManageMoviesView creates the layout for the "Manage Movies" view
    private VBox createManageMoviesView() {

        Label heading = new Label("Manage Movies");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label description = new Label(
            "Manage movies stored in your MongoDB collection: my_movies."
        );

        TableView<Movie> table = createMovieTable();

        Button createButton = new Button("Create");
        Button readButton = new Button("Read");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");

        Label status = new Label("Ready");

        // CREATE BUTTON
        createButton.setOnAction(e -> {

            Movie movie = showMovieDialog(null);

            if (movie == null) {
                return;
            }

            try {

                boolean success = controller.addMovie(
                    movie.getTitle(),
                    movie.getYear(),
                    movie.getGenres(),
                    movie.getDirectors(),
                    movie.getRating()
                );

                if (success) {
                    refreshMyMovies(table);
                    status.setText("Movie successfully created.");
                    showInfo("Success", "Movie added to MongoDB!");
                }

            } catch (Exception ex) {
                showError("Create Error", ex.getMessage());
            }
        });

        // READ BUTTON - refreshes the table
        readButton.setOnAction(e -> {

            refreshMyMovies(table);

            status.setText("Movies loaded from MongoDB.");
        });

        // UPDATE BUTTON
        updateButton.setOnAction(e -> {

            Movie selectedMovie = table.getSelectionModel()
                                    .getSelectedItem();

            if (selectedMovie == null) {
                showError(
                    "No Movie Selected",
                    "Please select a movie to update."
                );
                return;
            }

            Movie updatedMovie = showMovieDialog(selectedMovie);

            if (updatedMovie == null) {
                return;
            }

            try {

                var result = controller.updateMovie(updatedMovie);

                if (result.getMatchedCount() > 0) {

                    refreshMyMovies(table);

                    status.setText("Movie successfully updated.");

                    if (result.getModifiedCount() > 0) {
                        showInfo(
                            "Update Successful",
                            "The movie was successfully updated."
                        );
                    } else {
                        showInfo(
                            "No Changes",
                            "The movie was found, but no values changed."
                        );
                    }

                } else {

                    showError(
                        "Update Failed",
                        "No movie was found with that ID."
                    );
                }

            } catch (Exception ex) {
                showError("Update Error", ex.getMessage());
            }
        });

        // DELETE BUTTON
        deleteButton.setOnAction(e -> {

            Movie selectedMovie = table.getSelectionModel().getSelectedItem();

            if (selectedMovie == null) {
                showError("No Movie Selected", "Please select a movie to delete.");
                return;
            }

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

            confirmation.setTitle("Delete Movie");
            confirmation.setHeaderText("Delete " + selectedMovie.getTitle() + "?");
            confirmation.setContentText("This action cannot be undone.");

            var answer = confirmation.showAndWait();

            if (answer.isPresent() && answer.get() == ButtonType.OK) {
                try {

                    boolean deleted = controller.deleteMovie(selectedMovie.getId());

                    if (deleted) {

                        refreshMyMovies(table);

                        status.setText("Movie successfully deleted.");

                        showInfo("Delete Successful", "The movie was removed from MongoDB.");

                    } 
                    else {

                        showError("Delete Failed", "The movie could not be found.");
                    }

                } catch (Exception ex) {
                    showError("Delete Error", ex.getMessage());
                }
            }
        });

        HBox buttons = new HBox(10);

        buttons.getChildren().addAll(
            createButton,
            readButton,
            updateButton,
            deleteButton
        );

        VBox content = new VBox(15);

        content.getChildren().addAll(
            heading,
            description,
            buttons,
            table,
            status
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        content.setPadding(new Insets(20));

        // Load "existing" user-created movies
        refreshMyMovies(table);

        return content;
    }

    // refreshMyMovies refreshes the data in the "Manage Movies" table
    private void refreshMyMovies(TableView<Movie> table) {

        if (controller == null) {
            showError("Database Error", "MongoDB is not connected.");
            return;
        }

        try {

            var movies = controller.getAllMyMovies();

            table.setItems(FXCollections.observableArrayList(movies));

        } catch (Exception ex) {

            showError("Read Error", ex.getMessage());
        }
    }

    // showMovieDialog shows a pop-up menu used to create/update movie documents in the "Manage Movies" view
    private Movie showMovieDialog(Movie existingMovie) {

        boolean editing = existingMovie != null;

        Dialog<Movie> dialog = new Dialog<>();

        dialog.setTitle(editing ? "Update Movie" : "Create Movie");

        dialog.setHeaderText(editing ? "Edit movie information" : "Enter new movie information");

        ButtonType saveButton = new ButtonType(editing ? "Update" : "Create", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        TextField titleField = new TextField();
        TextField yearField = new TextField();
        TextField genreField = new TextField();
        TextField directorField = new TextField();
        TextField ratingField = new TextField();

        titleField.setPromptText("Movie title");
        yearField.setPromptText("Release year");
        genreField.setPromptText("Action, Drama, Comedy");
        directorField.setPromptText("Director names, separated by commas");
        ratingField.setPromptText("Rating between 0 and 10 (optional)");

        if (editing) {

            titleField.setText(existingMovie.getTitle());

            yearField.setText(existingMovie.getYear() == null ? "" : existingMovie.getYear().toString());

            genreField.setText(existingMovie.getGenres() == null ? "" : String.join(", ", existingMovie.getGenres()));

            directorField.setText(existingMovie.getDirectors() == null ? "" : String.join(", ", existingMovie.getDirectors()));

            ratingField.setText(existingMovie.getRating() == null ? "" : existingMovie.getRating().toString());
        }

        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);

        grid.add(new Label("Year:"), 0, 1);
        grid.add(yearField, 1, 1);

        grid.add(new Label("Genres:"), 0, 2);
        grid.add(genreField, 1, 2);

        grid.add(new Label("Directors:"), 0, 3);
        grid.add(directorField, 1, 3);

        grid.add(new Label("Rating:"), 0, 4);
        grid.add(ratingField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {

            if (button != saveButton) {
                return null;
            }

            try {

                String title = titleField.getText().trim();

                if (title.isBlank()) {
                    throw new IllegalArgumentException(
                        "Movie title is required."
                    );
                }

                int year = Integer.parseInt(yearField.getText().trim());

                java.util.List<String> genres =
                    java.util.Arrays.stream(genreField.getText().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isBlank())
                        .toList();

                java.util.List<String> directors =
                    java.util.Arrays.stream(directorField.getText().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isBlank())
                        .toList();

                String ratingText = ratingField.getText().trim();

                Double rating = ratingText.isBlank()
                    ? null
                    : Double.parseDouble(ratingText);

                return new Movie(
                    editing ? existingMovie.getId() : null,
                    title,
                    year,
                    genres,
                    directors,
                    rating
                );

            } catch (NumberFormatException ex) {

                showError(
                    "Invalid Input",
                    "Please enter a valid year and numeric rating."
                );

                return null;

            } catch (IllegalArgumentException ex) {

                showError("Invalid Input", ex.getMessage());

                return null;
            }
        });

        return dialog.showAndWait().orElse(null);
    }


    // ==============================
    // ALERT MESSAGES
    // ==============================

    // showError is a dynamic method that displays a pop-up error message
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "An unexpected error occurred." : message);
        alert.showAndWait();
    }

    // showInfo is a dynamic method that displays a pop-up message to display relevant information
    private void showInfo(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
