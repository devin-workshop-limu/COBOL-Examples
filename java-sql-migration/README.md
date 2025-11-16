# Java SQL Migration - PostgreSQL Database Connection

This Java project provides a modern replacement for the COBOL database connection approach used in `sql/sql_example.cbl`. It demonstrates how to establish and manage PostgreSQL database connections using Java JDBC with connection pooling.

## Overview

This implementation replaces the COBOL embedded SQL approach with native Java JDBC connectivity:

### COBOL Approach (Original)
- Uses `EXEC SQL CONNECT` with esqlOC precompiler
- Hardcoded connection string in WORKING-STORAGE section (lines 34-41 of `sql/sql_example.cbl`)
- Complex precompiler chain: esqlOC → OCSQL library → unixODBC → PostgreSQL driver
- Connection logic at lines 110-114 of `sql/sql_example.cbl`
- Error handling via SQLSTATE/SQLCODE (lines 442-471)

### Java Approach (This Implementation)
- Native JDBC with `DriverManager.getConnection()`
- HikariCP connection pooling for production-ready performance
- Configuration via properties file or programmatic setup
- Standard Java exception handling with SQLException
- No precompiler required - direct database connectivity

## Project Structure

```
java-sql-migration/
├── pom.xml                                    # Maven build configuration
├── README.md                                  # This file
└── src/
    └── main/
        ├── java/com/cobol/migration/
        │   ├── DatabaseConfig.java            # Configuration management
        │   ├── DatabaseConnectionManager.java # Connection pool manager
        │   └── DatabaseDemo.java              # Demo application
        └── resources/
            └── database.properties            # Database configuration
```

## Components

### DatabaseConfig
Manages database connection configuration, replacing the COBOL connection string:
- Supports properties file loading
- Provides default configuration matching COBOL settings
- Validates configuration parameters
- Generates JDBC URL from components

### DatabaseConnectionManager
Manages database connections using HikariCP connection pooling:
- Replaces `EXEC SQL CONNECT` functionality
- Provides connection pool initialization
- Handles connection acquisition and release
- Implements proper error handling
- Supports connection testing
- Clean shutdown with `close()` method

### DatabaseDemo
Demonstration application showing:
- Connection establishment
- Connection testing
- Error handling
- Proper resource cleanup

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- PostgreSQL database (same as COBOL example)
- Database created using `sql/create_test_db.sql`

## Configuration

The default configuration matches the COBOL connection string from `sql/sql_example.cbl`:

```properties
db.host=localhost
db.port=5432
db.database=cobol_db_example
db.username=postgres
db.password=password
```

Update `src/main/resources/database.properties` for your environment.

## Building

```bash
cd java-sql-migration
mvn clean package
```

## Running

### Using Default Configuration
```bash
mvn exec:java -Dexec.mainClass="com.cobol.migration.DatabaseDemo"
```

### Using Properties File
```bash
mvn exec:java -Dexec.mainClass="com.cobol.migration.DatabaseDemo" -Dexec.args="--use-properties"
```

### Running Compiled JAR
```bash
java -jar target/java-sql-migration-1.0.0.jar
```

## Dependencies

- **PostgreSQL JDBC Driver (42.7.1)**: Native PostgreSQL connectivity
- **HikariCP (5.1.0)**: High-performance JDBC connection pooling
- **SLF4J (2.0.9)**: Logging framework

## Error Handling

The implementation provides comprehensive error handling that replaces COBOL's SQLSTATE/SQLCODE approach:

### Connection Errors
- `DatabaseConnectionException`: Thrown when connection pool initialization fails
- `SQLException`: Thrown for database-specific errors with SQLSTATE and error codes

### Example Error Output
```
ERROR - Database connection error occurred
ERROR - SQLSTATE equivalent: Connection failed
ERROR - Error message: Failed to obtain connection from pool
```

## Comparison with COBOL Implementation

| Aspect | COBOL | Java |
|--------|-------|------|
| Connection Method | `EXEC SQL CONNECT` | `DriverManager.getConnection()` |
| Precompiler | esqlOC required | Not required |
| Connection String | Hardcoded in source | Properties file or programmatic |
| Connection Pooling | None | HikariCP |
| Error Handling | SQLSTATE/SQLCODE | SQLException with SQLSTATE |
| Disconnect | `EXEC SQL CONNECT RESET` | `connectionManager.close()` |

## Next Steps

This foundation supports the three main database operations from the COBOL program:
1. Display all accounts
2. Display disabled accounts  
3. Query accounts by search term

Future tickets will implement these query operations using Java PreparedStatements and ResultSets.

## Notes

- The complex COBOL precompiler approach (visible in `generated_sql_ex.cbl` at lines 173-180) is completely eliminated
- Java's native JDBC support provides direct database connectivity without intermediate layers
- HikariCP provides production-ready connection pooling for better performance and resource management
- Configuration is externalized for easier environment-specific deployment
