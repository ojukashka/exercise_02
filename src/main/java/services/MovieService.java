package services;

import models.Movie;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class MovieService {

    private final List<Movie> movies;

    // Die Filmliste wird über den Konstruktor "injiziert" (Dependency Injection)
    public MovieService(List<Movie> movies) {
        this.movies = movies;
    }

    public List<Movie> getAllMovies() {
        return this.movies;
    }

    // Geschäftslogik: Füge einen Film hinzu, wenn er noch nicht existiert
    public boolean addMovie(Movie newMovie) {
        boolean movieExists = movies.stream().anyMatch(movie -> moviesMatch(movie, newMovie));
        if (movieExists) {
            return false; // Film existiert bereits
        }
        movies.add(newMovie);
        return true; // Erfolgreich hinzugefügt
    }

    // Geschäftslogik: Lösche einen Film basierend auf Titel, Genre und Jahr
    public boolean deleteMovie(Movie movieToDelete) {
        return movies.removeIf(movie -> moviesMatch(movie, movieToDelete));
    }

    // Geschäftslogik: Aktualisiere einen Film basierend auf seiner ID
    public Optional<Movie> updateMovie(Movie updatedMovieData) {
        Optional<Movie> movieToUpdateOpt = movies.stream()
                .filter(movie -> movie.getId().equals(updatedMovieData.getId()))
                .findFirst();

        if (movieToUpdateOpt.isPresent()) {
            Movie movieToUpdate = movieToUpdateOpt.get();
            movieToUpdate.setTitle(updatedMovieData.getTitle());
            movieToUpdate.setGenre(updatedMovieData.getGenre());
            movieToUpdate.setReleaseYear(updatedMovieData.getReleaseYear());
            return Optional.of(movieToUpdate);
        }
        return Optional.empty(); // Film nicht gefunden
    }

    // Geschäftslogik für den neuen Search-Endpunkt
    public List<Movie> searchMovies(Map<String, String> queryParams) {
        return movies.stream()
                .filter(movie -> queryParams.get("title") == null ||
                        movie.getTitle().toLowerCase().contains(queryParams.get("title").toLowerCase()))
                .filter(movie -> queryParams.get("genre") == null ||
                        movie.getGenre().toLowerCase().contains(queryParams.get("genre").toLowerCase()))
                .filter(movie -> {
                    String yearStr = queryParams.get("releaseYear");
                    if (yearStr == null) return true;
                    try {
                        int year = Integer.parseInt(yearStr);
                        return movie.getReleaseYear() == year;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .collect(Collectors.toList());
    }

    private boolean moviesMatch(Movie movie1, Movie movie2) {
        return movie1.getTitle().equalsIgnoreCase(movie2.getTitle()) &&
                movie1.getGenre().equalsIgnoreCase(movie2.getGenre()) &&
                movie1.getReleaseYear() == movie2.getReleaseYear();
    }
}