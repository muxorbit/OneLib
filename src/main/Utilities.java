package main;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Scanner;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JRootPane;
import obj.*;

/**
 *
 * @author Damian Kluza
 * OneLib
 * This class stores the methods that are most commonly used across a lot of 
 * different classes
 */

public class Utilities {
    // Variables
    // Stores all accepted genres (24)
    public static final String genreArr [] = {"Adventure stories", "Classics"
            , "Crime", "Fairy tales, fables, and folk tales", "Fantasy"
            , "Historical fiction", "Horror", "Humour and satire"
            , "Literary fiction", "Mystery", "Poetry", "Plays", "Romance"
            , "Science fiction", "Short stories", "Thrillers", "War"
            , "Women’s fiction", "Young adult", "Autobiography and memoir"
            , "Biography", "Essays", "Non-fiction novel", "Self-help"};
    // Variables relating to when a book is checked in or out
    public static final boolean CHECKED_IN = true;
    public static final boolean CHECKED_OUT = false;
    
    // Variables relating to dates (loading and saving to access)
    // Loading from access formatter
    public static final DateTimeFormatter fromAccessFormatter = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
    
    // Output format
    public static final DateTimeFormatter outputFormatter = 
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    
    /* Loads all databases into a common place so that no other class creates
       another instance of a manager (avoids duplication) */
    public static BookManager bookManager = new BookManager();
    public static HistoryManager historyManager = new HistoryManager();
    public static RequestManager requestManager = new RequestManager();
    public static UserManager userManager = new UserManager();
    
    /* Checks whether a given string is an whole number (uses long so both int &
       long are acceptedd */
    public static boolean isWholeNumber(String wholeNumberStr) {
        /* Makes sure the string isn't empty and exists (has to be separate 
           otherwise will error out in the event it is null */
        if (wholeNumberStr == null) return false;
        if (wholeNumberStr.length() == 0) return false;
        
        /* Tries to convert the string into an long and if it fails to it
           will return that it isn't a whole number (false)*/
        try {
            long number = Long.parseLong(wholeNumberStr);
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }
        
        return true; // If it successfully converted it returns it is an long
    }
    
    /* Runs the given checks for any search query's (in the utilities class as 
       it is common to everywhere where the user can search) */
    public static String checkQuery(String query) {
        // Checks if the string exisits, returns if not
        if (query == null) return "Length";
        
        // Checks if the string is within length bounds, returns if so
        if (!lengthChecker(query, 250, 0)) return "Length";
        
        // Checks whether the string violates any rules, returns if so
        if (!violationChecker(query)) return "Violation";
        
        return "Valid"; // Returns that it is valid if got this far
    }
    
    /* Checks whether a given string is not empty and smaller or equal to the 
       max value it can be */
    public static boolean lengthChecker(String str, int max, int min) {
        // Makes sure the string isn't null (empty)
        if (str == null) return false;
        
        /* Returns whether the string is smaller than the given max length & not
           smaller than the minimum value */
        return str.length() <= max && str.length() >= min;
    }
    
    /* Checks whether the given string violates any set rules (data validation),
       so that strings are more readable for people managing them (ex. 
       Librarians) */
    public static boolean violationChecker(String str) {
        // Prepares variables for the validation checking
        str = str.toLowerCase();
        boolean valid = true;
        String violations [] = {"(", ")", "{", "}", "[", "]", "\""
                , ";", "<", ">", "\\", "|", "+", "=", "~", "*", "^"};
        
        /* Loops through every possible violation & checks if any match, if so
           it sets the boolean to show that the string is invalid & stops 
           checking any further to save resources */
        for (String violation : violations) {
            if (str.contains(violation)) {
                valid = false;
                break;
            }
        }
        
        // Returns whether the string is valid or not (true = valid)
        return valid;
    }
    
    // Converts a given string to a string array
    public static String[] stringToArray(String arrStr) {        
        // Makes sure that the string isn't empty (if it is returns nothing)
        if (arrStr.isBlank()) return new String [0];
        
        // Prepares the variables to be used
        arrStr = arrStr.substring(1, arrStr.length() - 1);
        int numberElements = 0;
        String tempArr [] = new String[10000000];
        Scanner sc = new Scanner(arrStr).useDelimiter(", ");
        
        // Moves the string into a temp array
        while (sc.hasNext()) {
            tempArr[numberElements] = sc.next();
            
            /* Checks whether the current element is the 4th genre (this is 
               because that genre has a comma in it so if it were to run 
               normally it would split the genre up into 3 entries rather than 1
               entry like it should be */
            if (tempArr[numberElements].equals("Fairy tales")) {
                tempArr[numberElements] += ", " + sc.next() + ", " + sc.next();
            }
            
            numberElements++;
        }
        
        // Moves the temp array to an array of the proper size
        String returnArr[] = new String[numberElements];
        System.arraycopy(tempArr, 0, returnArr, 0
                , numberElements);
        
        sc.close(); // Closes the scanner as done with it
        return returnArr; // Returns the proper array
    }
    
    /* Searches the given string array (that should be separated by '^') for the
       given query and returns what is found in a string array, if nothing is 
       found or the method need to return it returns the given fallback */
    public static String [] searchList(String query, String [] allEntries
            , String fallBack) {
        // Checks if the query contains the forbidden char & return if so
        if (query.contains("^")) {
            String returnStr [] = {fallBack};
            return returnStr;
        }
        
        // Prepares array for the string data to be loaded into
        String foundEntries [] = new String[allEntries.length];
        int numFound = 0;
        
        /* Iterates through all of the entries and their data and checks
           the data for the query and if it is found it copies the entry
           and its data to the array of entries found that will be returned */
        for (String entry : allEntries) {
            // Scanner used to remove the seperators in the entry's data
            Scanner sc = new Scanner(entry).useDelimiter("^");
            
            while (sc.hasNext()) {
                // Gets part of the entry's data
                String data = sc.next().toLowerCase(); 
                
                // Checks if the data contains the query
                if (data.contains(query.toLowerCase())) {
                    foundEntries[numFound] = entry;
                    numFound++;
                }
            }
        }
        
        // Sets up an array of the correct size that will be returned
        String returnArr [] = new String [numFound];
        
        /* If there are no entries it will change the array so that it will 
           display that there are no entries to the user, if there are it will 
           move that over to an array of the proper size, and convert it so that
           it displays in the correct format to the user */
        if (returnArr.length == 0) {
            returnArr = new String [1];
            returnArr[0] = fallBack;
        } else {
            System.arraycopy(foundEntries, 0, returnArr, 0
                    , numFound); // Moves to properly sized array
            
            // Corrects the format; \\ as ^ is a special symbol
            returnArr = convertSeparators("\\^", " - "
                    , returnArr);
        }
        
        return returnArr; // Returns the entries found
    }
    
    /* Converts the given LocalDateTime to a Date by converting the 
       LocalDateTime to a ZonedDateTime which is then converted to an instant 
       and from there is converted to a date which is returned */
    public static Date localDateTimeToDate(LocalDateTime ldt) {
        return Date.from(ldt.atZone(ZoneId.systemDefault())
                .toInstant());
    }
    
    /* Converts the given array of strings separated by the given oldSeparator 
       to a new array of strings that are separated by the given newSeparator */
    public static String [] convertSeparators(String oldSeparator
            , String newSeparator, String [] list) {
        // Prepares the string array that will use the new separator
        String convertedList [] = new String [list.length];
        
        // Initialises the string array
        for (int i = 0; i < convertedList.length; i++) {
            convertedList[i] = "";
        }
        
        /* Iterates through each item in the string array with the old separator
           , converts it to use the new separator and saves it in the new 
           separator array */
        for (int i = 0; i < list.length; i++) {
            // Prepares a scanner to break up the string with the old separator
            Scanner sc = new Scanner(list[i]).useDelimiter(oldSeparator);
            
            /* Joins the broken up strings with the new separator and moves it
               to the new separator array */
            while (sc.hasNext()) {
                convertedList[i] += sc.next() + newSeparator;
            }
            
            // Removes the extra separator at the end
            int entryLength = convertedList[i].length() - newSeparator.length();
            convertedList[i] = convertedList[i].substring(0
                    , entryLength);
        }
        
        return convertedList; // Returns the array using the new separator
    }
    
    /* Gets the due date of the history entry with the given bookID, memberID
       and is checked out */
    public static String getDueDate(int bookID, int memberID) {
        /* Gets the check out date of any history entries that are for the
           given bookID, memberID and are checked out (should never return more
           than 1 date) */
        String empty[] = {};
        String fields[] = {"CheckOutDate"};
        String DB[][] = main.DatabaseManager.select("tblHistory", fields
                ,0, false, empty, "", empty
                , "WHERE BookStatus = false AND BookID=" + bookID + " AND "
                + "MemberID=" + memberID);
            
        /* Makes sure that the array of dates returned isn't empty & if so
           converts the string of the date to an actual date and then adds 
           14 days to that to get the due date and then converts it to a
           string of a date (instead of a date with time) and then returns it;
           returns an empty string if the array is empty */
        if (DB != null) {
            if (DB.length != 0) {
                // Conv from string to date                    
                LocalDateTime checkOutDate = LocalDateTime.parse(DB[0][0]
                        , fromAccessFormatter);
                    
                // Get due date
                LocalDateTime dueDate = checkOutDate.plusDays(14);
                    
                // Add to string
                return dueDate.format(outputFormatter) + "";
            } else return "";
        } else return "";
    }
    
    /* Sends a message to the user using the rootPane of the UI that calls this 
       method (by passing that rootPane), the message is based on what a method
       has returned and is passed to this method, it is here as even though it 
       is a front end method, it is duplicated across all of the scripts and so
       had to be put into a central method to avoid signifigant duplication, 
       though this will mean that messages may be a little vauge */
    public static void messageSender(String result, JRootPane rootPane) {
        // Stores the message type that most of the messages use
        int errorMessageType = JOptionPane.ERROR_MESSAGE;
        
        // Displays a specific message based on what was returned by the methods
        switch(result) {
            case "Successful", "Member", "Librarian", "Password updated"
                    , "Username updated":
                JOptionPane.showMessageDialog(rootPane
                        , "The operation was done successfully!"
                        , "Operation successful"
                        , JOptionPane.PLAIN_MESSAGE);
                break;
            case "Length" :
                JOptionPane.showMessageDialog(rootPane
                        , "Error: 1+ detail(s) were too long/were empty! Try "
                                + "again"
                        , "Error: Invalid Details"
                        , errorMessageType);
                break;
            case "Violation" :
                JOptionPane.showMessageDialog(rootPane
                    , "Error: 1+ detail(s) violated the rules for details! Try "
                            + "again"
                    , "Error: Invalid Details"
                    , errorMessageType);
                break;
            case "Same":
                JOptionPane.showMessageDialog(rootPane
                    , "Error: Passwords were the same! Try Again"
                    , "Error: Invalid Password"
                    , errorMessageType);
                break;
            case "Incorrect" :
                JOptionPane.showMessageDialog(rootPane
                        , "Error: Incorrect username or password! Try "
                                + "again"
                        , "Error: Invalid Credentials"
                        , errorMessageType);
                break;
            case "Invalid" :
                JOptionPane.showMessageDialog(rootPane
                    , "Error: 1+ detail(s) were invalid! Try Again"
                    , "Error: Invalid Details"
                    , errorMessageType);
                break;
            case "Invalid Date":
                JOptionPane.showMessageDialog(rootPane
                    , "Error: Date entered was invalid! Try Again"
                    , "Error: Invalid Date"
                    , errorMessageType);
                break;
            case "Used":
                JOptionPane.showMessageDialog(rootPane
                    , "Error: Entered username is already used! Try Again"
                    , "Error: Invalid Username"
                    , errorMessageType);
                break;
            case "ISBN":
                JOptionPane.showMessageDialog(rootPane
                        , "Error: ISBN was invalid! Try again"
                        , "Error: Invalid ISBN"
                        , errorMessageType);
                break;
            case "Genre":
                JOptionPane.showMessageDialog(rootPane
                        , "Error: Genre was invalid! Try again"
                        , "Error: Invalid Genre"
                        , errorMessageType);
                break;
            case "CheckOutTimes":
                JOptionPane.showMessageDialog(rootPane
                        , "Error: The number of times checked out was invalid! "
                                + "Try again"
                        , "Error: Invalid number of check out times"
                        , errorMessageType);
                break;
            case "Status":
                JOptionPane.showMessageDialog(rootPane
                        , "Error: Checked in status was invalid! Try again"
                                + "again"
                        , "Error: Invalid Status"
                        , errorMessageType);
                break;
            case "Invalid Selection":
                JOptionPane.showMessageDialog(rootPane
                        , "Error: The selection in the list was invalid! Try "
                                + "again"
                        , "Error: Invalid Selection"
                        , errorMessageType);
                break;
            case "Limit reached":
                JOptionPane.showMessageDialog(rootPane
                        , "Error: You have reached the maximum number of "
                                + "books that one user can\nhave checked out at"
                                + "one point in time (10 books)! Check in a "
                                + "book before you\ncheck out another book."
                        , "Error: Limit reached"
                        , errorMessageType);
                break;
            case "Icon missing":
                JOptionPane.showMessageDialog(rootPane
                        , "Error: Icon not found!\nTo fix please restore icon "
                                + "or reinstall program!"
                        , "Error: Icon missing", errorMessageType);
        }
    }
}
