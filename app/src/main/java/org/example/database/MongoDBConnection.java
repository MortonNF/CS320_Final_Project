package org.example.database;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

// This class connects MongoDB Database to the application
public class MongoDBConnection implements AutoCloseable{
    
    // private fields relating to the MongoDB Cluster and it's collection
    private final MongoClient mongoClient;
    private final MongoDatabase database;

    // constructor connects the database cluster to the application
    public MongoDBConnection() {

        String connectionString = System.getenv("MONGODB_URI");

        if(connectionString == null || connectionString.isBlank()) {
            throw new IllegalStateException("MongoDB connection string not configured.");
        }

        mongoClient = MongoClients.create(connectionString);

        database = mongoClient.getDatabase("sample_mflix");

        database.runCommand(new org.bson.Document("ping", 1));

        System.out.println("Successfully connected to MongoDB Atlas!");
    }

    // Used by other classes to return the connection and access the data
    public MongoDatabase getDatabase() {
        return database;
    }

    // When the application closes, so does the connection to the database
    @Override 
    public void close() {
        mongoClient.close();
    }
}
