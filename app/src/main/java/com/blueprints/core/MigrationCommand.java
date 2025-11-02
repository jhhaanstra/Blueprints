package com.blueprints.core;

import org.flywaydb.core.Flyway;

public class MigrationCommand {

    public static void main(String[] args) {
        String database = System.getenv("DB_NAME");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        // Create the Flyway instance and point it to the database
        Flyway flyway = Flyway.configure().dataSource("jdbc:postgresql://localhost:5432/" + database, user, password).load();

        // Start the migration
        flyway.migrate();
    }
}
