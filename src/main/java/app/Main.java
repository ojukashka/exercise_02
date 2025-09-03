package app;

import com.sun.net.httpserver.HttpServer;
import controllers.MovieController;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        MovieController movieController = new MovieController();

        server.createContext("/api/movies/getAll", movieController);
        server.createContext("/api/movies/add", movieController);
        server.createContext("/api/movies/delete", movieController);
        server.createContext("/api/movies/update", movieController);
        server.createContext("/api/movies/search", movieController);

        server.setExecutor(Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors()));
        System.out.println("HTTP server started on http://localhost:" + port);
        server.start();
    }
}
