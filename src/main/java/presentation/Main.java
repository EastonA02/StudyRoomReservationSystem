package presentation;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Main {

    public static void main(String[] args) throws IOException {

        //load database configuration
        Properties properties = new Properties();

        FileInputStream file = new FileInputStream("mongodb.properties");
        properties.load(file);
        file.close();

        String uri = properties.getProperty("mongodb.uri");
        String databaseName = properties.getProperty("mongodb.database");

        //connect to MongoDB
        MongoClient client = MongoClients.create(uri);
        MongoDatabase database = client.getDatabase(databaseName);

        //repositories and service will be initialized here


        client.close();
    }
}