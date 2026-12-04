package org.example;

import org.example.database.MongoDBConnection;
import org.bson.Document;
import com.mongodb.client.MongoCollection;

public class MongoDBConnectionTest {

    // This class allows a user to test their connection to the database without launching the application
    public static void main(String[] args) {

        try (MongoDBConnection connection = new MongoDBConnection()) {

            MongoCollection<Document> movies =
                connection.getDatabase().getCollection("movies");

            System.out.println("\nSuccessfully connected!");

            System.out.println("Total movies: " + movies.countDocuments());

            System.out.println("\nFirst five movies:");

            // Displays top 5 movies from the database to prove connection
            for (Document movie : movies.find().limit(5)) {

                System.out.println("-------------------------");
                System.out.println("Title: " + movie.getString("title"));
                System.out.println("Year: " + movie.get("year"));
                System.out.println("Genres: " + movie.get("genres"));
            }

        } catch (Exception e) {

            System.out.println("MongoDB test failed!");
            e.printStackTrace();
        }
    }
}