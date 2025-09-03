package models;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Movie {
    private UUID id;
    private String title;
    private String genre;
    private int releaseYear;

    public Movie() {
        this.id = UUID.randomUUID();
    }

    public Movie(String title, String genre, int releaseYear) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.genre = genre;
        this.releaseYear = releaseYear;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    @Override
    public String toString() {
        return String.format("Movie{id=%s, title='%s', genre='%s', releaseYear=%d}",
                id, title, genre, releaseYear);
    }

    public static List<Movie> generateDummyMovies() {
        String[] titles = {
                "Inception", "The Dark Knight", "Interstellar", "Memento", "Dunkirk",
                "Parasite", "Whiplash", "Arrival", "Blade Runner 2049", "The Prestige",
                "Mad Max: Fury Road", "Joker", "Her", "La La Land", "Moonlight",
                "Get Out", "The Social Network", "The Grand Budapest Hotel", "Ex Machina", "Spotlight"
        };
        String[] genres = {"Action", "Drama", "Comedy", "Sci-Fi", "Thriller"};
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        ThreadLocalRandom rnd = ThreadLocalRandom.current();

        return IntStream.range(0, 20)
                .mapToObj(i -> new Movie(
                        titles[rnd.nextInt(titles.length)],
                        genres[rnd.nextInt(genres.length)],
                        rnd.nextInt(currentYear - 40, currentYear + 1)
                ))
                .collect(Collectors.toList()); // 3. Sammle alle erstellten Objekte in einer Liste
    }
}
