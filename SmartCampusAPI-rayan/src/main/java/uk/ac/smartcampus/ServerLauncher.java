package uk.ac.smartcampus;

import java.net.URI;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

public class ServerLauncher {
    public static final String SERVER_URI = "http://localhost:8080/api/v1/";

    public static void main(String[] args) {
        try {
            final ApiConfiguration config = new ApiConfiguration();
            final HttpServer server = GrizzlyHttpServerFactory.createHttpServer(URI.create(SERVER_URI), config);
            
            System.out.println("==================================================");
            System.out.println("Smart Campus API running at: " + SERVER_URI);
            System.out.println("==================================================");
            
            Thread.currentThread().join();
        } catch (Exception e) {
            System.err.println("Server failed to start: " + e.getMessage());
        }
    }
}
