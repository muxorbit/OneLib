package main;

import com.toedter.calendar.JDateChooser;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class Login {
    public static UserManager um = new UserManager();
    
    public Login() {
        // Empty constuctor as will only be static methods
    }
    
    /* Checks the given credentials & returns if the user can log in (& which 
       user type the user is */
    public static String loginUser(String username, String password) {
        if (!um.checkPassword(username, password)) {
            return "Incorrect";
        }
        
        // Returns what type of user the user is so that they can be logged in
        return um.checkUserType(username);
    }
    
    /* Checks whether the user is the first person to use the current instance
       of the application */
    public static boolean isFirstUser() {
        return um.findAvailableLibrarianID() == 0;
    }
    
    // Validates data & if valid it creates a new member with the given data
    public static String createLibrarian(String username, char [] password) {
        /* Data validation (makes sure strings are right length and don't 
           violate any rules (ex. SQL commands), if they do it won't create
           the member but rather return why it didn't */
        if (!lengthChecker(username, 250, 1)) return "Length";
        if (!violationChecker(username)) return "Violation";
        
        // Converts the char array to a string and then hashes it for security
        String pword = String.valueOf(password);
        password = new char[0]; // Overwrites char array for security
        pword = Hasher.hashString(pword);
        
        // Creates a new librarian using the data
        um.addLibrarian(0, username, pword);
        return "Librarian"; // Retuns that a librarian was successfully created
    }
    
    // Validates data & if valid it creates a new member with the given data
    public static String createMember(String fN, String IDN, String username
            , char [] password, JDateChooser jd, String g) {
        // Converts the char array to a str then hashes it for security
        String pword = String.valueOf(password);
        password = new char[0]; // Overwrites char array for security
        
        // Data validation (see above comment), also makes sure date is valid
        if (!lengthChecker(fN, 250, 1) || !lengthChecker(IDN, 13
                , 13) || !lengthChecker(username, 250, 1)
                || !lengthChecker(g, 1, 1) 
                || !lengthChecker(pword, 250, 8)) return "Length";
        if (!violationChecker(fN) || !violationChecker(IDN) 
                || !violationChecker(username) 
                || !violationChecker(g) 
                || !violationChecker(pword)) return "Violation";
        if (jd.getDate() == null) return "Invalid Date";
        
        // TO DO - CHECK ID IS A NUMBER
        
        // Generates necessary arrays for the creation of a new member
        int mID = um.findAvailableMemberID();
        String hBID [] = {};
        
        // Converts the date chooser to a LocalDateTime that can be used
        LocalDateTime dob = jd.getDate().toInstant().atZone(
                ZoneId.systemDefault()).toLocalDateTime();
        // Makes sure the date of birth isn't in the future/is possible
        if (dob.isAfter(LocalDateTime.now())) return "Invalid Date";
        
        pword = Hasher.hashString(pword);
        
        // Creates a new member using the data
        um.addMember(mID, fN, dob, g.charAt(0), IDN, username, pword
                , hBID);
        return "Member"; // Returns that a new member was successfully created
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
        String violations [] = {"(", ")", "{", "}", "[", "]", "\"", "'", "?"
                , "_", ";", ":", "<", ">", "\\", "|", "+", "-", "=", "`", "~"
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
