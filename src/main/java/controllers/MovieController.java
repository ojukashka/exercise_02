package controllers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.google.gson.Gson;
import models.Movie;
import services.MovieService;
import utils.ApiUtils;
import utils.HttpUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MovieController implements HttpHandler {

    private final MovieService movieService;
    private final Gson gson = new Gson();

    // Der Controller initialisiert den Service mit den Dummy-Daten
    public MovieController() {
        this.movieService = new MovieService(Movie.generateDummyMovies());
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // Routing zur richtigen Methode
        switch (path) {
            case "/api/movies/getAll":
                handleGetAllRequest(exchange, method);
                break;
            case "/api/movies/search": // Neuer Endpunkt
                handleSearchRequest(exchange, method);
                break;
            case "/api/movies/add":
                handleAddRequest(exchange, method);
                break;
            case "/api/movies/delete":
                handleDeleteRequest(exchange, method);
                break;
            case "/api/movies/update":
                handleUpdateRequest(exchange, method);
                break;
            default:
                HttpUtils.sendResponse(exchange, 404, gson.toJson(Map.of("error", "Path not found")));
                break;
        }
    }

    private void handleGetAllRequest(HttpExchange exchange, String method) throws IOException {
        if (!"GET".equals(method)) {
            HttpUtils.sendErrorResponse(exchange, 405, "Method not allowed");
            return;
        }
        List<Movie> movies = movieService.getAllMovies();
        String jsonResponse = gson.toJson(movies);
        HttpUtils.sendResponse(exchange, 200, jsonResponse);
    }

    // Handler für den neuen Endpunkt
    private void handleSearchRequest(HttpExchange exchange, String method) throws IOException {
        if (!"GET".equals(method)) {
            HttpUtils.sendErrorResponse(exchange, 405, "Method not allowed");
            return;
        }
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> queryParams = ApiUtils.parseQueryParams(query);
        List<Movie> foundMovies = movieService.searchMovies(queryParams);
        String jsonResponse = gson.toJson(foundMovies);
        HttpUtils.sendResponse(exchange, 200, jsonResponse);
    }

    private void handleAddRequest(HttpExchange exchange, String method) throws IOException {
        if (!"PUT".equals(method)) {
            HttpUtils.sendErrorResponse(exchange, 405, "Method not allowed");
            return;
        }
        String requestBody = HttpUtils.readRequestBody(exchange);
        Movie newMovie = gson.fromJson(requestBody, Movie.class);

        if (newMovie == null || newMovie.getTitle() == null || newMovie.getGenre() == null) {
            HttpUtils.sendErrorResponse(exchange, 400, "Invalid movie data");
            return;
        }

        if (movieService.addMovie(newMovie)) {
            HttpUtils.sendResponse(exchange, 201, gson.toJson(Map.of("message", "Movie added successfully")));
        } else {
            HttpUtils.sendErrorResponse(exchange, 400, "Movie already exists");
        }
    }

    private void handleDeleteRequest(HttpExchange exchange, String method) throws IOException {
        if (!"DELETE".equals(method)) {
            HttpUtils.sendErrorResponse(exchange, 405, "Method not allowed");
            return;
        }
        String requestBody = HttpUtils.readRequestBody(exchange);
        Movie movieToDelete = gson.fromJson(requestBody, Movie.class);

        if (movieToDelete == null || movieToDelete.getTitle() == null || movieToDelete.getGenre() == null) {
            HttpUtils.sendErrorResponse(exchange, 400, "Invalid movie data");
            return;
        }

        if (movieService.deleteMovie(movieToDelete)) {
            HttpUtils.sendResponse(exchange, 200, gson.toJson(Map.of("message", "Movie deleted successfully")));
        } else {
            HttpUtils.sendErrorResponse(exchange, 404, "Movie not found");
        }
    }

    private void handleUpdateRequest(HttpExchange exchange, String method) throws IOException {
        if (!"POST".equals(method)) {
            HttpUtils.sendErrorResponse(exchange, 405, "Method not allowed");
            return;
        }
        String requestBody = HttpUtils.readRequestBody(exchange);
        Movie updatedMovieData = gson.fromJson(requestBody, Movie.class);

        if (updatedMovieData == null || updatedMovieData.getId() == null || updatedMovieData.getTitle() == null) {
            HttpUtils.sendErrorResponse(exchange, 400, "Invalid movie data");
            return;
        }

        Optional<Movie> updatedMovie = movieService.updateMovie(updatedMovieData);

        if (updatedMovie.isPresent()) {
            HttpUtils.sendResponse(exchange, 200, gson.toJson(Map.of("message", "Movie updated successfully")));
        } else {
            HttpUtils.sendErrorResponse(exchange, 404, "Movie not found");
        }
    }
}