package com.cobol.migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseDemo {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseDemo.class);
    
    public static void main(String[] args) {
        logger.info("Starting Database Connection Demo");
        logger.info("This demo replaces the COBOL EXEC SQL CONNECT functionality");
        
        DatabaseConnectionManager connectionManager = null;
        
        try {
            DatabaseConfig config = loadConfiguration(args);
            logger.info("Loaded configuration: {}", config);
            
            connectionManager = new DatabaseConnectionManager(config);
            logger.info("Database connection manager initialized");
            
            logger.info("Testing database connection...");
            connectionManager.testConnection();
            logger.info("Connection test successful!");
            
            try (Connection conn = connectionManager.getConnection()) {
                logger.info("Successfully obtained connection from pool");
                logger.info("Connection is valid: {}", conn.isValid(5));
                logger.info("Database product: {}", conn.getMetaData().getDatabaseProductName());
                logger.info("Database version: {}", conn.getMetaData().getDatabaseProductVersion());
            }
            
            logger.info("Connection successfully closed and returned to pool");
            
        } catch (DatabaseConnectionManager.DatabaseConnectionException e) {
            logger.error("Database connection error occurred", e);
            logger.error("SQLSTATE equivalent: Connection failed");
            logger.error("Error message: {}", e.getMessage());
            System.exit(1);
        } catch (SQLException e) {
            logger.error("SQL error occurred", e);
            logger.error("SQLSTATE: {}", e.getSQLState());
            logger.error("Error code: {}", e.getErrorCode());
            logger.error("Error message: {}", e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            logger.error("Unexpected error occurred", e);
            System.exit(1);
        } finally {
            if (connectionManager != null) {
                logger.info("Closing database connection pool...");
                connectionManager.close();
                logger.info("Database connection pool closed successfully");
            }
        }
        
        logger.info("Database Connection Demo completed successfully");
    }
    
    private static DatabaseConfig loadConfiguration(String[] args) {
        if (args.length > 0 && args[0].equals("--use-properties")) {
            logger.info("Loading configuration from properties file");
            return DatabaseConfig.fromProperties("database.properties");
        } else {
            logger.info("Using default configuration (matching COBOL connection string)");
            return DatabaseConfig.createDefault();
        }
    }
}
