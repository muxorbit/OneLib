package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Damian Kluza
 * IT PAT - OneLib
 */

public class DatabaseManager {
    // Variables
    private static Connection conn;
    public static final String DATABASEPATH = "jdbc:ucanaccess://res/OneLib.accdb";
}
