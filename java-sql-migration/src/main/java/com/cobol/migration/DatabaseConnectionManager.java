package com.cobol.migration;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnectionManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionManager.class);
    
    private HikariDataSource dataSource;
    private boolean isConnected;
    
    public DatabaseConnectionManager(DatabaseConfig config) {
        this.isConnected = false;
        initializeDataSource(config);
    }
    
    private void initializeDataSource(DatabaseConfig config) {
        try {
            HikariConfig hikariConfig = new HikariConfig();
            
            hikariConfig.setJdbcUrl(config.getJdbcUrl());
            hikariConfig.setUsername(config.getUsername());
            hikariConfig.setPassword(config.getPassword());
            
            hikariConfig.setMaximumPoolSize(10);
            hikariConfig.setMinimumIdle(2);
            hikariConfig.setConnectionTimeout(30000);
            hikariConfig.setIdleTimeout(600000);
            hikariConfig.setMaxLifetime(1800000);
            
            hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
            hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
            hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            
            this.dataSource = new HikariDataSource(hikariConfig);
            
            logger.info("Database connection pool initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize database connection pool", e);
            throw new DatabaseConnectionException("Failed to initialize connection pool", e);
        }
    }
    
    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new DatabaseConnectionException("Connection pool is not available");
        }
        
        try {
            Connection connection = dataSource.getConnection();
            if (!isConnected) {
                isConnected = true;
                logger.info("Database connection established successfully");
            }
            return connection;
        } catch (SQLException e) {
            logger.error("Failed to obtain database connection", e);
            throw new DatabaseConnectionException("Failed to obtain connection from pool", e);
        }
    }
    
    public void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                logger.info("Database connection test successful");
            }
        } catch (SQLException e) {
            logger.error("Database connection test failed", e);
            throw new DatabaseConnectionException("Connection test failed", e);
        }
    }
    
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            isConnected = false;
            logger.info("Database connection pool closed");
        }
    }
    
    public boolean isConnected() {
        return isConnected && dataSource != null && !dataSource.isClosed();
    }
    
    public static class DatabaseConnectionException extends RuntimeException {
        public DatabaseConnectionException(String message) {
            super(message);
        }
        
        public DatabaseConnectionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
