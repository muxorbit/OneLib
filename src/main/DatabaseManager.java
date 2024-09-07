package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;
import java.sql.Timestamp;
import static main.Utilities.OUTPUTFORMATTER;

/**
 *
 * @author Djkcool
 * IT PAT - OneLib
 */

public class DatabaseManager {
    // Variables
    private static Connection conn;
    public static final String DATABASEPATH = "jdbc:ucanaccess://res/OneLib.acc"
            + "db;jackcessOpener=main.CryptCodecOpener";
    
    /* Variable to access database, char array and different name so that it 
       cannot be grabbed from memory */
    private static final char [] OPENSESAME = {'v', 'X', '7', '3', 'v', '&', '1'
            , '2', 'T', 'U', 'n', '6', '7', '!', '8', 'T', 'H', '&', '!', 'g'};
    
    /* Runs a select command on the DB with all given parameters
    Example of how to use the select method:
    String temp[] = new String[0];
    String DB[][] = DatabaseManager.select("tblMembers", temp,
            0, false, temp, "", temp, "");
    for (int i = 0; i < DB.length; i++) {
            for (int j = 0; j < DB[i].length; j++) {
                System.out.print(DB[i][j] + "\t");
            }
            System.out.println("");
        }
    */
    public static String [][] select(String tbl, String fields[], int top,
            boolean distinct, String group[], String having, String order[],
            String conditions) {
        // Placeholder string array to be replaced with actual returned values
        String[][] returnStr = new String[0][0];
        
        try {
            conn = DriverManager.getConnection(DATABASEPATH, "OneLib"
                    , String.valueOf(OPENSESAME));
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
            for (String field : fields) {
                sql += field + ", ";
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
            
            for (String group1 : group) {
                tempG += group1 + ", ";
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
            
            for (String order1 : order) {
                tempO += order1 + ", ";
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
            
            /* Closes the database connection & the prepared statement as done 
            with it */
            sqlStmt.close();
            conn.close();
            
            /* Stores data returned from statement in array with a start of 1000
               rows and the number of columns (will be expanded every 1000th 
               row as if it expanded every row it would become incredibly 
               inefficient incredibly fast (~5x slower than this at only 100 
               rows) */
            String tempArray [][] = new String [1000][rsmd.getColumnCount()];
            int numRows = 0;
            
            /* Goes through each row the database returned and then saves each
               column in that row and saves it to a string array and if the
               string array needs to be extended it will be extended */
            while (rs.next()) {
                // Goes through each column in the row
                for (int i = 0; i < rsmd.getColumnCount(); i++) {
                    tempArray[numRows][i] = rs.getString(i + 1);
                }
                
                numRows++; // Increments the number of rows
                
                /* Checks if the array's size needs to be increased (will be a
                   factor of 1000 if it needs to be increased as it is only
                   increased in increments of 1000 */
                if (numRows % 1000 == 0) {
                    /* Increases the size of the array;
                       Creates another temporary array is 1000 rows bigger than 
                       the smaller temp array as it is only increasing the array
                       every 1000 rows to try to maintain some efficiency */
                    String [][] bigTempArray = new String
                            [tempArray.length + 1000][tempArray[0].length];
                
                    // Copies the smaller temp array over
                    System.arraycopy(tempArray, 0, bigTempArray
                            , 0, tempArray.length);
                
                    // Sets the smaller array to the bigger array
                    tempArray = bigTempArray;
                } 
            }
            
            // Copies data to a new array with the extra row removed
            returnStr = new String[numRows][rsmd.getColumnCount()];
            
            for (int i = 0; i < numRows; i++) {
                System.arraycopy(tempArray[i], 0, returnStr[i], 0
                        , rsmd.getColumnCount());
            }
        } catch (SQLException ex) {
            displayDatabaseError(ex);
        }
        return returnStr;
    }
    
    /* Inserts values into the given table in the database with the given 
       columns, values, values' types, and conditions; The values are added 
       separately to the prepared statement to avoid SQL injection
    
    Example of how to use the insert method:
    LocalDateTime ldt = LocalDateTime.now();
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy"
            + " hh:mm:ss a");
    String locDateStr = dtf.format(ldt);
      
    String columns [] = new String [2];
    columns[0] = "MemberFullName";
    columns[1] = "MemberDateOfBirth";
    String values [] = new String [2];
    values[0] = "\"John Doe\"";
    values[1] = "#" + locDateStr + "#";
    DatabaseManager.insert("tblMembers", columns, values, "");
    */
    public static void insert(String tbl, String [] columns, String [] values,
            String valueTypes [], String conditions) {
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH, "OneLib"
                    , String.valueOf(OPENSESAME));
            String sql = "INSERT INTO ";
            
            sql += tbl;
            
            if (columns.length > 0) {
                sql += "(";
            }
            
            // Adds each column in the array to the statement
            for (String column : columns) {
                sql += column + ", ";
            }
            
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
            
            for (String value : values) {
                tempV += "?, ";
            }
            
            if (tempV.contains(",")) {
                String temp = tempV.substring(0,
                        tempV.lastIndexOf(","));
                String temp2 = tempV.substring(tempV.lastIndexOf(",") + 2);
                sql += temp + temp2 + ") ";
            }
            
            sql += "\n" + conditions;
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            
            sqlStmt = addValuesToStatement(sqlStmt, values, valueTypes);
            
            sqlStmt.executeUpdate();
            
            sqlStmt.close();
            conn.close();
        } catch (SQLException ex) {
            displayDatabaseError(ex);
        }
    }
    
    /* Example of how to use the update method:
    String change [] = new String[1];
    change[0] = "MemberUsername=\"JDxUpdated\"";
    DatabaseManager.update("tblMembers", change, "WHERE MemberID=1");
    */
    public static void update(String tbl, String change []
            , String changeTypes [], String conditions) {
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH, "OneLib"
                    , String.valueOf(OPENSESAME));
            String sql = "UPDATE ";
            
            // No need for check for whether the change array is empty as this
            // method does nothing if its empty
            sql += tbl + "\nSET ";
            
            // Adds each change in the array to the statement
            for (String change1 : change) {
                sql += "?, ";
            }
            
            if (sql.contains(",")) {
                String temp = sql.substring(0,
                        sql.lastIndexOf(","));
                String temp2 = sql.substring(sql.lastIndexOf(",") + 1);
                sql = temp + temp2;
            }
            
            sql += "\n" + conditions;
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            
            sqlStmt = addValuesToStatement(sqlStmt, change
                    , changeTypes);
            
            sqlStmt.executeUpdate();
            
            sqlStmt.close();
            conn.close();
        } catch (SQLException ex) {
            displayDatabaseError(ex);
        }
    }
    
    // Example of how to use the delete method:
    //DatabaseManager.delete("tblMembers", "WHERE MemberID=1");
    public static void delete(String tbl, String conditions) {
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH, "OneLib"
                    , String.valueOf(OPENSESAME));
            String sql = "DELETE FROM ";
            
            sql += tbl;
            
            sql += "\n" + conditions;
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            sqlStmt.executeUpdate();
            
            sqlStmt.close();
            conn.close();
        } catch (SQLException ex) {
            displayDatabaseError(ex);
        }
    }
    
    /* Gets the average of all the fields in a given column that match the given
    conditions
    Example of how to use the getAvg method:
    System.out.println(DatabaseManager.getAvg("tblMembers",
            "MemberDateOfBirth", ""));
    */
    public static String getAvg(String tbl, String column, String conditions) {
        String returnStr = "";
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH, "OneLib"
                    , String.valueOf(OPENSESAME));
            String sql = "SELECT AVG(";
            
            // Adds the column & table to get the average from
            sql += column + ")\nFROM " + tbl;
            
            sql += "\n" + conditions;
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            ResultSet rs = sqlStmt.executeQuery();
            
            while (rs.next()) {
                // Uses getString to avoid any data type mismatch issues with
                // integers, doubles, dates etc.
                returnStr = rs.getString(1);
            }
            
            sqlStmt.close();
            conn.close();
        } catch (SQLException ex) {
            displayDatabaseError(ex);
        }
        return returnStr;
    }
    
    /* Counts all the instances of the given column that match the given
       conditions 
       Example of how to use the count method 
        int numCheckedIn = main.DatabaseManager.count("tblHistory"
                , "*", "WHERE BookStatus=true");
        if (numCheckedIn <= 0) return "0d";
    */
    public static int count(String tbl, String column, String conditions) {
        int returnInt = -1;
        try {
            // Variables
            conn = DriverManager.getConnection(DATABASEPATH, "OneLib"
                    , String.valueOf(OPENSESAME));
            String sql = "SELECT COUNT(";
            
            // Adds the column & table to get the average from
            sql += column + ")\nFROM " + tbl;
            
            sql += "\n" + conditions;
            
            // Execute the SQL command
            PreparedStatement sqlStmt = conn.prepareStatement(sql);
            ResultSet rs = sqlStmt.executeQuery();
            
            while (rs.next()) {
                returnInt = rs.getInt(1);
            }
            
            sqlStmt.close();
            conn.close();
        } catch (SQLException ex) {
            displayDatabaseError(ex);
        }
        return returnInt;
    }
    
    /* Gets each value and its associated type and then adds it to the prepared
       statement according to it's data type */
    private static PreparedStatement addValuesToStatement(
            PreparedStatement sqlStmt, String values [], String valueTypes[]) {
        try {
            // Iterates through each variable and adds it to the statement
            for (int i = 0; i < values.length; i++) {
                switch (valueTypes[i]) {
                    case "String":
                        sqlStmt.setString(i + 1, values[i]);
                        break;
                    case "int":
                        sqlStmt.setInt(i + 1, Integer.parseInt(values[i]));
                        break;
                    case "boolean":
                        sqlStmt.setBoolean(i + 1
                                , Boolean.parseBoolean(values[i]));
                        break;
                    case "Date":
                        /* Makes sure the date exists and if not it sets the 
                           date in the database to null */
                        if (values[i] == null) {
                            sqlStmt.setNull(i + 1, java.sql.Types.TIMESTAMP);
                            break;
                        }
                        
                        /* Parses the LocalDateTime from a string (string so all
                           var types can be passed) */
                        LocalDateTime ldt = LocalDateTime.parse(values[i]
                                , OUTPUTFORMATTER);
                        
                        /* Converts the ldt to a timestamp so that it can be 
                           added to the database and then adds it to the 
                           statement */
                        sqlStmt.setTimestamp(i + 1
                                , Timestamp.valueOf(ldt));
                        break;
                    default:
                        /* If it is not one of the known data types it will just
                           enter nothing into the database as it can't enter it
                           if it doesn't know what data type it is */
                        sqlStmt.setNull(i + 1, java.sql.Types.NULL);
                        break;
                 }
            } 
        } catch (SQLException ex) {
            displayDatabaseError(ex);
        }
        
        return sqlStmt;
    }
    
    /* Displays a message to the user telling them that there is something wrong
       with the database (ex. if they delete the database it will tell them the
       database is missing) and then exits the program as it cannot function 
       properly without the databse functioning */
    private static void displayDatabaseError(SQLException ex) {
        JOptionPane.showMessageDialog(null
                , "Error! There is a problem with the database!"
                        + "\nError code: " + ex 
                        + "\nPlease reinstall the program!"
                , "Database Error!", JOptionPane.ERROR_MESSAGE);
        System.exit(0);
    }
}
