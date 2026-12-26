package main;

import com.toedter.calendar.JDateChooser;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneId;
import javax.swing.JTextField;
import static main.Utilities.*;

/**
 *
 * @author muxorbit
 * OneLib
 */

public class Login {
    
    /* Checks the given credentials & returns if the user can log in (& which 
       user type the user is */
    public static String loginUser(String username, String password) {
        if (!userManager.checkPassword(username, password)) {
            return "Incorrect";
        }
        
        // Returns what type of user the user is so that they can be logged in
        return userManager.checkUserType(username);
    }
    
    /* Checks whether the user is the first person to use the current instance
       of the application (1st since install) */
    public static boolean isFirstUser() {
        return userManager.findAvailableLibrarianID() == 0;
    }
    
    // Validates data & if valid it creates a new member with the given data
    public static String createLibrarian(String username, char [] password) {
        /* Data validation (makes sure strings are right length and don't 
           violate any rules (ex. SQL commands), if they do it won't create
           the member but rather return why it didn't */
        if (!lengthChecker(username, 250, 1)) {
            return "Length; Username";
        }
        if (!violationChecker(username)) return "Violation; Username";
        
        // Converts the char array to a string and then hashes it for security
        String pword = String.valueOf(password);
        password = new char[0]; // Overwrites char array for security
        pword = Hasher.hashString(pword);
        
        /* Gets the first available ID for librarians and uses it, if it really
           is the first user it will be 0 if it isn't it will prevent any errors
           resulting from duplication of IDs */
        int ID = userManager.findAvailableLibrarianID();
        
        // Creates a new librarian using the data
        userManager.addLibrarian(ID, username, pword);
        
        // Retuns that a librarian was successfully created
        return "Librarian; new"; 
    }
    
    // Validates data & if valid it creates a new member with the given data
    public static String createMember(JTextField fullName, JTextField IDNumber
            , String username, char [] password, JDateChooser jd
            , JTextField gender) {
        // Converts textfields into strings of the data inputed into them
        String fN = fullName.getText();
        String IDN = IDNumber.getText();
        String g = gender.getText();
        
        // Converts the char array to a str then hashes it for security
        String pword = String.valueOf(password);
        password = new char[0]; // Overwrites char array for security
        
        /* Data validation (see above comment), also makes sure date is valid &
           makes sure the ID is a number */
        
        // Checks lengths
        if (!lengthChecker(fN, 250, 1)) return "Length; Full name";
        if (!lengthChecker(IDN, 13, 13)) return "Length; ID number";
        if (!lengthChecker(username, 250, 1)) 
            return "Length; Username";
        if (!lengthChecker(g, 1, 1)) return "Length; Gender";
        if (!lengthChecker(pword, 250, 8)) return "Length; Password";
        
        // Checks for symbol violations (has symbols when shouldn't)
        if (!violationChecker(fN)) return "Violation; Full name";
        if (!violationChecker(IDN)) return "Violation; ID number";
        if (!violationChecker(username)) return "Violation; Username";
        if (!violationChecker(g))  return "Violation; Gender";
        if (!violationChecker(pword)) return "Violation; Password";
        
        // Checks for number violations (has number when shouldn't)
        if (containsDigits(fN)) return "Number violation; Full name";
        if (containsDigits(g)) return "Number violation; Gender";
        
        // Checks others
        if (jd.getDate() == null) return "Invalid; Date entered";
        if (!isWholeNumber(IDN)) return "Invalid; ID number";
        
        // Generates necessary arrays for the creation of a new member
        int mID = userManager.findAvailableMemberID();
        String hBID [] = {};
        
        // Converts the date chooser to a LocalDateTime that can be used
        LocalDateTime dob = jd.getDate().toInstant().atZone(
                ZoneId.systemDefault()).toLocalDateTime();
        
        /* Makes sure the date of birth isn't in the future & is after 1900
           and therefore only one that is possible */
        LocalDateTime min = LocalDateTime.of(1900, Month.JANUARY
                , 1, 0, 0);
        if (dob.isAfter(LocalDateTime.now()) && dob.isBefore(min)) {
            return "Invalid; Date entered";
        }
        
        pword = Hasher.hashString(pword);
        
        // Creates a new member using the data
        userManager.addMember(mID, fN, dob, g.toUpperCase().charAt(0)
                , IDN, username, pword, hBID);
        
        // Returns that a new member was successfully created
        return "Member; new"; 
    }
}
