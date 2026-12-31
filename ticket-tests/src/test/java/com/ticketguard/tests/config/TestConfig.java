package com.ticketguard.tests.config;

import java.nio.file.Path;
import java.nio.file.Paths;

// Settings can be changed from the command line, for example:
// mvnw.cmd test -DbaseUrl=https://staging.example.com
public final class TestConfig {

    private TestConfig() {
    }

    public static String baseUrl() {
        return System.getProperty("baseUrl", "http://localhost:8080");
    }

    // Points at the app's H2 file: ../ticket-app/data/ticketdb
    // IFEXISTS=TRUE makes it fail clearly if the app has not created the database yet.
    public static String dbUrl() {
        String fromProperty = System.getProperty("dbUrl");
        if (fromProperty != null) {
            return fromProperty;
        }
        Path file = Paths.get("..", "ticket-app", "data", "ticketdb").toAbsolutePath().normalize();
        return "jdbc:h2:file:" + file.toString().replace('\\', '/')
                + ";MODE=MSSQLServer;AUTO_SERVER=TRUE;IFEXISTS=TRUE";
    }

    public static String dbUser() {
        return System.getProperty("dbUser", "sa");
    }

    public static String dbPassword() {
        return System.getProperty("dbPassword", "");
    }
}