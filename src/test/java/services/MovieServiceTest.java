package services;

import models.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MovieServiceTest {

    private MovieService movieService;
    private List<Movie> testMovies;

    // Diese Methode wird vor jedem Test ausgeführt
    @BeforeEach
    void setUp() {
        testMovies = new ArrayList<>();
        Movie movie1 = new Movie("Inception", "Sci-Fi", 2010);
        Movie movie2 = new Movie("The Dark Knight", "Action", 2008);
        Movie movie3 = new Movie("Joker", "Drama", 2019);

        // Feste IDs für vorhersagbare Tests setzen
        movie1.setId(java.util.UUID.fromString("80ebb67c-a751-4c23-88f2-f7c3475d3388"));

        testMovies.add(movie1);
        testMovies.add(movie2);
        testMovies.add(movie3);

        movieService = new MovieService(testMovies);
    }

    @Test
    void testAddMovie_whenMovieDoesNotExist_shouldAddMovie() {
        // Given
        Movie newMovie = new Movie("Parasite", "Thriller", 2019);

        // When
        boolean result = movieService.addMovie(newMovie);

        // Then
        assertTrue(result);
        assertEquals(4, testMovies.size());
    }

    @Test
    void testAddMovie_whenMovieAlreadyExists_shouldNotAddMovie() {
        // Given
        Movie existingMovie = new Movie("Inception", "Sci-Fi", 2010);

        // When
        boolean result = movieService.addMovie(existingMovie);

        // Then
        assertFalse(result);
        assertEquals(3, testMovies.size());
    }

    @Test
    void testDeleteMovie_whenMovieExists_shouldRemoveMovie() {
        // Given
        Movie movieToDelete = new Movie("The Dark Knight", "Action", 2008);

        // When
        boolean result = movieService.deleteMovie(movieToDelete);

        // Then
        assertTrue(result);
        assertEquals(2, testMovies.size());
    }

    @Test
    void testSearchMovies_withPartialTitle_shouldReturnMatchingMovies() {
        // Given
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("title", "dark"); // Partial und case-insensitiv

        // When
        List<Movie> results = movieService.searchMovies(queryParams);

        // Then
        assertEquals(1, results.size());
        assertEquals("The Dark Knight", results.get(0).getTitle());
    }

    @Test
    void testSearchMovies_withMultipleParams_shouldReturnMatchingMovies() {
        // Given
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("title", "Incep");
        queryParams.put("genre", "Sci-Fi");
        queryParams.put("releaseYear", "2010");

        // When
        List<Movie> results = movieService.searchMovies(queryParams);

        // Then
        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
    }

    @Test
    void testUpdateMovie_whenMovieExists_shouldUpdateDetails() {
        // Given
        Movie updatedData = new Movie("Inception Remastered", "Thriller", 2025);
        updatedData.setId(java.util.UUID.fromString("80ebb67c-a751-4c23-88f2-f7c3475d3388"));

        // When
        var result = movieService.updateMovie(updatedData);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Inception Remastered", result.get().getTitle());
        assertEquals(2025, result.get().getReleaseYear());
    }
}