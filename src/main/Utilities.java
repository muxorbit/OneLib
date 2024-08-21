package main;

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
    
    /* Loads all databases into a common place so that no other class creates
       another instance of a manager (avoids duplication) */
    public static BookManager bookManager = new BookManager();
    public static HistoryManager historyManager = new HistoryManager();
    public static RequestManager requestManager = new RequestManager();
    public static UserManager userManager = new UserManager();
    
    // Checks whether a given string is an long
    public static boolean isLong(String longStr) {
        /* Makes sure the string isn't empty and exists (has to be separate 
           otherwise will error out in the event it is null */
        if (longStr == null) return false;
        if (longStr.length() == 0) return false;
        
        /* Tries to convert the string into an long and if it fails to it
           will return that it isn't an long (false)*/
        try {
            long number = Long.parseLong(longStr);
        } catch (NumberFormatException e) {
            return false;
        }
        
        return true; // If it successfully converted it returns it is an long
    }
    
    /* Checks whether a given string is not empty and smaller or equal to the 
       max value it can be */
    public static boolean lengthChecker(String str, int max, int min) {
        /* Returns whether the string is smaller than the given max length & not
           smaller than the minimum value */
        return str.length() <= max && str.length() >= min;
    }
    
    /* Checks whether the given string violates any set rules (data validation),
       to prevent things like SQL injection */
    public static boolean violationChecker(String str) {
        // Prepares variables for the validation checking
        str = str.toLowerCase();
        boolean valid = true;
        String violations [] = {"(", ")", "{", "}", "[", "]", "\"", "'"
                , "_", ";", "<", ">", "\\", "|", "+", "-", "=", "`", "~"
                , "select", "insert", "delete", "update", "drop", " tbl", "*"
                , "^", "where", "order by", "group by", " count", " top "
                , " distinct ", " from ", "having ", " into", "values ", "set "
                , " avg"};
        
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
}
