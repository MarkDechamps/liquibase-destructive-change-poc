package com.example;

import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {

    private static final String DB_URL = "jdbc:sqlite:liquibase_demo.db";
    private static final String CHANGELOG = "db/changelog/db.changelog-master.xml";

    public static void main(String[] args) {
        System.out.println("Starting application — running Liquibase migrations...");

        try (Connection connection = DriverManager.getConnection(DB_URL)) {
            runMigrations(connection);
            System.out.println("Migrations completed successfully. Application is ready.");
        } catch (LiquibaseException e) {
            System.err.println("Liquibase migration failed: " + e.getMessage());
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void runMigrations(Connection connection) throws LiquibaseException, SQLException {
        Database database = DatabaseFactory.getInstance()
            .findCorrectDatabaseImplementation(new JdbcConnection(connection));

        // ClassLoaderResourceAccessor resolves files from the classpath (src/main/resources).
        // The liquibase-linter parser extension on the classpath hooks in automatically via
        // ServiceLoader and validates changelogs before any migration is executed.
        try (Liquibase liquibase = new Liquibase(CHANGELOG, new ClassLoaderResourceAccessor(), database)) {
            liquibase.update("");
        }
    }
}
