package com.cobol.migration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private String host;
    private int port;
    private String database;
    private String username;
    private String password;
    
    public DatabaseConfig(String host, int port, String database, String username, String password) {
        validateConfig(host, database, username, password);
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
    }
    
    private void validateConfig(String host, String database, String username, String password) {
        if (host == null || host.trim().isEmpty()) {
            throw new IllegalArgumentException("Database host cannot be null or empty");
        }
        if (database == null || database.trim().isEmpty()) {
            throw new IllegalArgumentException("Database name cannot be null or empty");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Database username cannot be null or empty");
        }
        if (password == null) {
            throw new IllegalArgumentException("Database password cannot be null");
        }
    }
    
    public static DatabaseConfig fromProperties(String propertiesFile) {
        Properties props = new Properties();
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream(propertiesFile)) {
            if (input == null) {
                throw new IllegalArgumentException("Unable to find " + propertiesFile);
            }
            props.load(input);
            
            String host = props.getProperty("db.host", "localhost");
            int port = Integer.parseInt(props.getProperty("db.port", "5432"));
            String database = props.getProperty("db.database");
            String username = props.getProperty("db.username");
            String password = props.getProperty("db.password");
            
            return new DatabaseConfig(host, port, database, username, password);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration from " + propertiesFile, e);
        }
    }
    
    public static DatabaseConfig createDefault() {
        return new DatabaseConfig(
            "localhost",
            5432,
            "cobol_db_example",
            "postgres",
            "password"
        );
    }
    
    public String getJdbcUrl() {
        return String.format("jdbc:postgresql://%s:%d/%s", host, port, database);
    }
    
    public String getHost() {
        return host;
    }
    
    public int getPort() {
        return port;
    }
    
    public String getDatabase() {
        return database;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }
    
    @Override
    public String toString() {
        return String.format("DatabaseConfig{host='%s', port=%d, database='%s', username='%s'}",
                host, port, database, username);
    }
}
