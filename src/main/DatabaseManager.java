package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

/**
 *
 * @author Damian Kluza
 * IT PAT - OneLib
 */

public class DatabaseManager {
    // Variables
    private static Connection conn;
    public static final String DATABASEPATH = "jdbc:ucanaccess://res/OneLib.acc"
            + "db";
    
    // Runs a select command on the DB with all given parameters
    public static String [][] select(String tbl, String fields[], int top,
            boolean distinct, String group[], String having, String order[],
            String conditions) {
        
        // Placeholder string array to be replaced with actual returned values
        String[][] returnStr = new String[0][0];
        
        try {
            conn = DriverManager.getConnection(DATABASEPATH);
            String sql = "SELECT ";
            
            // Adds the TOP part of the statement if there is
            if (top > 0) {
                sql += "TOP " + top + " ";
            }
            
            // Adds the DISTINCT part of the statement if there is
            if (distinct) {
                sql += "DISTINCT ";
            }
            
            // Adds each field in the array to the statement
            for (int i = 0; i < fields.length; i++) {
                sql += fields[i] + ", ";
            }
            
            // Removes the extra ',' & if there isn't then that means there 
            // wasn't any fields & so it adds a star instead
            if (sql.contains(",")) {
                String temp = sql.substring(0,
                        sql.lastIndexOf(","));
                String temp2 = sql.substring(sql.lastIndexOf(",") + 1);
                sql = temp + temp2;
            } else {
                sql += "* ";
            }
            
            sql += "FROM " + tbl;
            
            // Adds the GROUP BY commands if passed
            if (group.length > 0) {
                sql += " GROUP BY ";
            }
            
            // Temp string to hold GROUP BY commands to check for ',' without
            // influence from the rest of the program
            String tempG = "";
            
            for (int i = 0; i < group.length; i++) {
                tempG += group[i] + ", ";
            }
            
            if (tempG.contains(",")) {
                String temp = tempG.substring(0,
                        tempG.lastIndexOf(","));
                String temp2 = tempG.substring(tempG.lastIndexOf(",") + 1);
                sql += temp + temp2;
            }
            
            // Adds the HAVING part of the statement if there is
            if (!having.isEmpty()) {
                sql += "\nHAVING " + having;
            }
            
            // Adds the ORDER BY part of the statement if there is
            if (order.length > 0) {
                sql += "\nORDER BY ";
            }
            
            String tempO = "";
            
            for (int i = 0; i < order.length; i++) {
                tempO += order[i] + ", ";
            }
            
            if (tempO.contains(",")) {
                String temp = tempO.substring(0,
                        tempO.lastIndexOf(","));
                String temp2 = tempO.substring(tempO.lastIndexOf(",") + 1);
                sql += temp + temp2;
            }
            
            // Adds the conditions part of the statement if there is
            sql += "\n" + conditions;
            
            // Compiles & runs statement
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            ResultSet rs = sqlStmt.executeQuery();
            ResultSetMetaData rsmd = rs.getMetaData();
            
            // Stores data returned from statement in array with unlimited rows
            // as number of rows currently unknown
            String tempArray [][] = new String [1000000][20];
            int numRows = 0;
            while (rs.next()) {
                for (int i = 0; i < rsmd.getColumnCount(); i++) {
                    tempArray[numRows][i] = rs.getString(i + 1);
                }
                numRows++;
            }
            
            // Saves data in a new array with the now known amount of rows
            returnStr = new String[numRows][rsmd.getColumnCount()];
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < rsmd.getColumnCount(); j++) {
                    returnStr[i][j] = tempArray[i][j];
                }
                
            }
            
            // Closes the database connection as done with it
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return returnStr;
    }
    
    public static void insert(String tbl, String [] columns, String [] values,
            String conditions) {
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH);
            String sql = "INSERT INTO ";
            
            sql += tbl;
            
            if (columns.length > 0) {
                sql += "(";
            }
            
            // Adds each column in the array to the statement
            for (int i = 0; i < columns.length; i++) {
                sql += columns[i] + ", ";
            }
            
            // Removes the extra ',' & closes the () & if there isn't then that 
            // means there wasn't any columns & so it adds a star instead
            if (sql.contains(",")) {
                String temp = sql.substring(0,
                        sql.lastIndexOf(","));
                String temp2 = sql.substring(sql.lastIndexOf(",") + 2);
                sql = temp + temp2 + ") ";
            }
            
            if (values.length > 0) {
                sql += "\nVALUES (";
            }
            
            // Temp string to hold the values to check for ',' without
            // influence from the rest of the program
            String tempV = "";
            
            for (int i = 0; i < values.length; i++) {
                tempV += values[i] + ", ";
            }
            
            if (tempV.contains(",")) {
                String temp = tempV.substring(0,
                        tempV.lastIndexOf(","));
                String temp2 = tempV.substring(tempV.lastIndexOf(",") + 2);
                sql += temp + temp2 + ") ";
            }
            
            // Adds the conditions part of the statement if there is
            sql += "\n" + conditions;
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            sqlStmt.executeUpdate();
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    public static void update(String tbl, String change [], String conditions) {
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH);
            String sql = "UPDATE ";
            
            // No need for check for whether the change array is empty as this
            // method does nothing if its empty
            sql += tbl + "\nSET ";
            
            // Adds each change in the array to the statement
            for (int i = 0; i < change.length; i++) {
                sql += change[i] + ", ";
            }
            
            // Removes the extra ',' & closes the () & if there isn't then that 
            // means there wasn't any columns & so it adds a star instead
            if (sql.contains(",")) {
                String temp = sql.substring(0,
                        sql.lastIndexOf(","));
                String temp2 = sql.substring(sql.lastIndexOf(",") + 1);
                sql = temp + temp2;
            }
            
            // Adds the conditions part of the statement if there is
            sql += "\n" + conditions;
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            sqlStmt.executeUpdate();
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    public static void delete(String tbl, String conditions) {
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH);
            System.out.println("Database connection successful\n");
            String sql = "DELETE FROM ";
            
            sql += tbl;
            
            // Adds the conditions part of the statement if there is
            sql += "\n" + conditions;
            
            System.out.println(sql + "\n");
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            int rows = 0;
            rows += sqlStmt.executeUpdate();
            
            if (rows > 0) {
                System.out.println(rows + " record was/were deleted.");
            }
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    public static String getAvg(String tbl, String column, String conditions) {
        String returnStr = "";
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH);
            System.out.println("Database connection successful\n");
            String sql = "SELECT AVG(";
            
            // Adds the column & table to get the average from
            sql += column + ")\nFROM " + tbl;
            
            // Adds the conditions part of the statement if there is
            sql += "\n" + conditions;
            
            System.out.println(sql + "\n");
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            ResultSet rs = sqlStmt.executeQuery();
            
            while (rs.next()) {
                // Uses getString to avoid any data type mismatch issues with
                // integers, doubles, dates etc.
                returnStr = rs.getString(1);
            }
            
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return returnStr;
    }
}
