package member.backEnd;

import java.util.ArrayList;
import static main.Utilities.userManager;

/**
 *
 * @author muxorbit
 * OneLib
 * Back-end class of MemberUI
 */

public class MemberBE {
    /* Determines/finds any notifications for the current user, and then returns
       them in an array, if there are none then it will return 1 entry in the 
       array that says that */
    public static String [] updateNotifications(String username) {
        // Finds any notifications and preps them to be returned in an array
        String overdueBooks [] = findOverdueBooks(username);
        
        // Moves notifications to an array where they can be returned to user
        String returnArr[] = overdueBooks;
        
        // Returns that there are no notifications if array is still empty
        if (returnArr.length == 0) {
            returnArr = new String [1];
            returnArr[0] = "No notifications";
        }
        
        return returnArr; // Returns the array with all the notifications
    }
    
    /* Helper method that finds all the books that are overdue (14d since check 
       out) */
    private static String [] findOverdueBooks(String username) {
        int memberID = userManager.findMemberUsernameID(username);
        
        /* Preps then loads (finds) any books for this member (via history
           entries) that are 14d+ overdue by using the database */
        String empty[] = {};
        String fields[] = {"BookID", "DAY(NOW() - CheckOutDate)", "MemberID"};
        ArrayList<ArrayList<String>> DB = main.DatabaseManager.select(
                "tblHistory", fields, 0, false, empty
                , "", empty, "WHERE BookStatus = false AND DAY(NOW()"
                        + " - CheckOutDate) >= 14 AND MemberID=" + memberID);
        
        // Moves them into an array that can be returned
        String returnArr[] = new String[DB.size()];
        for (int i = 0; i < DB.size(); i++) {
            int daysOverdue = Integer.parseInt(DB.get(i).get(1));
            
            returnArr[i] = DB.get(i).get(0) 
                    + " (ID) has been overdue for " + daysOverdue + "d";
        }
        
        return returnArr; // Returns said array
    }
}
