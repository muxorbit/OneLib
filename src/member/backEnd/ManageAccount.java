package member.backEnd;

import com.toedter.calendar.JDateChooser;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import static main.Utilities.containsDigits;
import member.Member;
import static main.Utilities.lengthChecker;
import static main.Utilities.localDateTimeToDate;
import static main.Utilities.userManager;
import static main.Utilities.violationChecker;

/**
 *
 * @author muxorbit
 * OneLib
 * Back-end of ManageAccountUI
 */

public class ManageAccount {
    // Returns the data of the Member with the given username as a string array
    public static String [] getUserData(String username) {
        // Gets the Member with the given username (and therefore it's data)
        Member member = userManager.getMember(
                userManager.findMemberUnamePos(username));
        
        // Prepares a string array that'll be returned & will contain the data
        String returnArr [] = new String [5];
        
        // Saves the data to the array
        returnArr[0] = member.getFullName();
        returnArr[1] = "" + member.getDateOfBirth().toLocalDate();
        returnArr[2] = member.getIDNumber();
        returnArr[3] = "" + member.getGender();
        returnArr[4] = member.getUsername();
        
        return returnArr; // Returns the array
    }
    
    /* Runs checks and if passed will update the full name of the Member with
       the given username to the given full name */
    public static String updateFullName(JTextField fullNameField
            , String username) {
        // Converts the field to a string
        String fullName = fullNameField.getText();
        
        // Makes sure that the full name is valid (returns error if not)
        if (!violationChecker(fullName)) return "Violation; Full name";
        if (!lengthChecker(fullName, 250, 1)) return "Length; Full "
                + "name";
        if (containsDigits(fullName)) return "Number violation; Full "
                + "name";
        
        // Gets the current Member from the manager
        Member member = userManager.getMember(
                userManager.findMemberUnamePos(username));
        
        // Checks if there were changes to the user's full name & returns if not
        if (member.getFullName().equals(fullName)) return "No changes";
        
        // Updates its full name
        member.setFullName(fullName);
        
        // Saves the change back to the manager and therefore the database
        userManager.setMember(member, username);
        
        return "Successful"; // Returns that the operation was done successfully
    }
    
    /* Runs checks and if passed will update the gender of the Member with the
       given username */
    public static String updateGender(JTextField genderField, String username) {
        // Converts the text field to a string
        String genderStr = genderField.getText();
        
        // Makes sure that the string is valid (returns error if not)
        if (!lengthChecker(genderStr, 1, 1)) return "Length; Gender";
        if (!violationChecker(genderStr)) return "Violation; Gender";
        if (containsDigits(genderStr)) return "Number violation; Gender";
        
        // Converts the string to a char
        char gender = genderStr.toUpperCase().charAt(0);
        
        // Gets the current Member from the manager
        Member member = userManager.getMember(
                userManager.findMemberUnamePos(username));
        
        // Checks if there was a change to the user's gender & returns if not
        if (member.getGender() == gender) return "No changes";
        
        // Updates its gender
        member.setGender(gender);
        
        // Saves the change back to the manager and thererfore the database
        userManager.setMember(member, username);
        
        return "Successful"; // Returns that the operation was done successfully
    }
    
    /* Runs checks and if passed will update the username of the Member with the
       given username */
    public static String updateUsername(JTextField usernameField
            , String username) {
        // Converts the text field to a string
        String newUsername = usernameField.getText();
        
        // Makes sure that the string is valid (returns error if not)
        if (!lengthChecker(newUsername, 250, 1)) 
            return "Length; Username";
        if (!violationChecker(newUsername)) return "Violation; Username";
        
        /* Runs the method to update the username of the user with the given
           username to the given new username and returns what the method
           returns */
        return userManager.updateUsername(username, newUsername);
    }
    
    /* Runs checks and if passed will update the password of the Member with the
       given username */
    public static String updatePassword(JPasswordField oldPasswordField
            , JPasswordField newPasswordField, String username) {
        // Converts the new password field to a string
        char [] passwordChars = newPasswordField.getPassword();
        String newPassword = String.valueOf(passwordChars);
        
        /* Converts the old password field to a string (overwrites new password 
           for security) */
        passwordChars = oldPasswordField.getPassword();
        String oldPassword = String.valueOf(passwordChars);
        
        passwordChars = new char [0] ;// Overwrites char array for security
        
        /* Checks whether the password are the right length and if so runs the
           method to update the password and returns what that method returns,
           if not returns that the passwords were the incorrect length */
        if (lengthChecker(oldPassword, 250, 8) 
                && lengthChecker(newPassword, 250,8)) {
                return userManager.updatePassword(oldPassword
                        , newPassword, username);
        } else if (oldPassword.length() != 0 || newPassword.length() != 0) {
                return "Length; Password";
        }
        
        // If got this far no changes would have been made so returns that
        return "No changes";
    }
    
    /* Runs checks and if passed will update the date of birth the Member with
       the given username */
    public static String updateDateOfBirth(JDateChooser dobPicker
            , String username) {
        // Makes sure that there is a date in the date picker
        if (dobPicker.getDate() == null) return "Invalid; Date entered";
        
        // Converts the date chooser to a LocalDateTime that can be used
        LocalDateTime dob = dobPicker.getDate().toInstant().atZone(
                ZoneId.systemDefault()).toLocalDateTime();
        
        /* Makes sure the date of birth isn't in the future & is after 1900
           and therefore only one that is possible */
        LocalDateTime min = LocalDateTime.of(1900, Month.JANUARY
                , 1, 0, 0);
        if (dob.isAfter(LocalDateTime.now()) && dob.isBefore(min)) {
            return "Invalid; Date entered";
        }
        
        // Gets the current Member from the manager
        Member member = userManager.getMember(
                userManager.findMemberUnamePos(username));
        
        // Updates its date of birth
        member.setDateOfBirth(dob);
        
        // Saves the change back to the manager and therefore the database
        userManager.setMember(member, username);
        
        return "Successful"; // Returns that the operation was done successfully
    }
    
    /* Gets the date of birth of the Member with the given username and converts
       it from a LocalDateTime to a Date by getting it at the system's current 
       time zone and converting that to a Instant and from that to a Date and 
       then returns that date */
    public static Date getDateOfBirth(String username) {
        // Gets date of local date time
        LocalDateTime dobLdt = userManager.getMember(
                userManager.findMemberUnamePos(username))
                .getDateOfBirth();
        
        // Converts LocalTimeDate to date and returns it
        return localDateTimeToDate(dobLdt);
    }
}
