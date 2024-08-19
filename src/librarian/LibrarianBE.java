package librarian;

import javax.swing.JTextField;
import main.Login;

/**
 *
 * @author Djkcool
 * OneLib
 * BE - Back End
 */

public class LibrarianBE {
    
    /* The librarian script passes information and this method will check and if
       applicable it will update the credentials of the current librarian */
    public static String [] updateCredentials(String oldUsername
            , JTextField username, JTextField oldPassword
            , JTextField newPassword) {
        // Variables to store the strings the user entered
        String uname = username.getText();
        String oldPword = oldPassword.getText();
        String newPword = newPassword.getText();
        String [] returnStr = {"No update", "No update"};
        
        /* Checks whether the password has stuff in it & is the correct size and 
           runs the method to update it if it is and returns the output of that
           method, if not correct size returns an error explaining to the user 
           that the length is wrong */
        if (Login.lengthChecker(oldPword, 250, 8) 
                && Login.lengthChecker(newPword, 250,8)) {
                returnStr[1] = Login.um.updatePassword(oldPword
                    , newPword, oldUsername);
            } else if (oldPword.length() != 0 || newPword.length() != 0) {
                returnStr[1] = " Length";
            }
        
        // Same as above but just for the username
        if (Login.lengthChecker(uname, 250, 1)) { 
            returnStr[0] = Login.um.updateUsername(oldUsername, uname);
        } else if (uname.length() != 0) returnStr[0] = "Length";
        
        return returnStr; // Returns the result of these operations
    }
}
