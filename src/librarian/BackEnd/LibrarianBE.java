package librarian.backEnd;

import java.util.ArrayList;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import static main.Utilities.lengthChecker;
import static main.Utilities.userManager;
import static main.Utilities.violationChecker;

/**
 *
 * @author muxorbit
 * OneLib
 * BE - Back End
 */


public class LibrarianBE {
    
    /* The librarian script passes information and this method will check and if
       applicable it will update the credentials of the current librarian */
    public static String [] updateCredentials(String oldUsername
            , JTextField username, JPasswordField oldPassword
            , JPasswordField newPassword) {
        // Variables to store the username the user entered
        String uname = username.getText();
        
        // Converts the password the user entered from field to char to string
        char oldPwordChars [] = oldPassword.getPassword();
        char newPwordChars [] = newPassword.getPassword();
        String oldPword = String.valueOf(oldPwordChars);
        String newPword = String.valueOf(newPwordChars);
        
        // Overwrites char arrays for security
        oldPwordChars = new char [0];
        newPwordChars = new char [0];
        
        // Sets the default values of the string that will be returned
        String [] returnStr = {"No update", "No update"};
        
        /* Checks whether the password has stuff in it & is the correct size and 
           runs the method to update it if it is and returns the output of that
           method, if not correct size returns an error explaining to the user 
           that the length is wrong */
        if (lengthChecker(oldPword, 250, 8) 
                && lengthChecker(newPword, 250,8)) {
                returnStr[1] = userManager.updatePassword(oldPword
                    , newPword, oldUsername);
            } else if (oldPword.length() != 0 || newPword.length() != 0) {
                returnStr[1] = "Length; Password";
            }
        
        // Same as above but just for the username
        if (lengthChecker(uname, 250, 1) 
                && violationChecker(uname)) { 
            returnStr[0] = userManager.updateUsername(oldUsername
                    , uname);
        } else if (uname.length() != 0) {
            returnStr[0] = "Length; Username";
        } else if (!violationChecker(uname)) {
            returnStr[0] = "Violation; Username";
        }
        
        return returnStr; // Returns the result of these operations
    }
    
    /* Determines/finds any notifications for the current user, and then returns
       them in an array, if there are none then it will return 1 entry in the 
       array that says that */
    public static String [] updateNotifications() {
        // Finds any notifications and preps them to be returned in an array
        String popularRequests [] = findPopularRequests();
        String overdueBooks [] = findOverdueBooks();
        String returnArr[] = new String[popularRequests.length 
                + overdueBooks.length];
        
        // Moves them to array to be returned
        System.arraycopy(popularRequests, 0, returnArr, 0
                , popularRequests.length);
        System.arraycopy(overdueBooks, 0, returnArr
                , popularRequests.length, overdueBooks.length);
        
        // Returns that there are no notifications if array is still empty
        if (returnArr.length == 0) {
            returnArr = new String [1];
            returnArr[0] = "No notifications";
        }
        
        return returnArr; // Returns the array with all the notifications
    }
    
    /* Helper method that finds all the requests that have over 100 requests 
       each (By ISBN) */
    private static String [] findPopularRequests() {
        /* Prepares then loads (finds) any requests in the database with more 
           than 100 requests */
        String empty[] = {};
        String fields[] = {"RequestISBN", "RequestAmount"};
        ArrayList<ArrayList<String>> DB = main.DatabaseManager.select(
                "tblRequests", fields, 0, false, empty
                , "", empty, "WHERE RequestAmount >= 100");
        
        // Moves those requests into an array that can be returned
        String returnArr [] = new String[DB.size()];
        for (int i = 0; i < DB.size(); i++) {
            returnArr[i] = DB.get(i).get(0) 
                    + " (ISBN) has over 100 requests";
        }
        
        return returnArr; // Returns the array they were moved to
    }
    
    /* Helper method that finds all the books (HistoryEntries) that are overdue
       for more than 30 days (it takes 14 days before a book is overdue, so 30+
       14 days = 44 days before a book will notify a librarian) */
    private static String [] findOverdueBooks() {
        /* Preps then loads (finds) any books (via history entries) that are 
           30d+ overdue by using the database */
        String empty[] = {};
        String fields[] = {"BookID", "DAY(NOW() - CheckOutDate)"};
        ArrayList<ArrayList<String>> DB = main.DatabaseManager.select(
                "tblHistory", fields, 0, false, empty
                , "", empty, "WHERE BookStatus = false AND DAY(NOW()"
                        + " - CheckOutDate) >= 44");
        
        // Moves them into an array that can be returned
        String returnArr[] = new String[DB.size()];
        for (int i = 0; i < DB.size(); i++) {
            int daysOverdue = Integer.parseInt(DB.get(i).get(1)) 
                    - 14;
            
            returnArr[i] = DB.get(i).get(0) 
                    + " (ID) has been overdue for " + daysOverdue + "d";
        }
        
        return returnArr; // Returns said array
    }
}
