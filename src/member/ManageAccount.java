package member;

import static main.Utilities.userManager;

/**
 *
 * @author Damian Kluza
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
        returnArr[1] = "" + member.getDateOfBirth();
        returnArr[2] = member.getIDNumber();
        returnArr[3] = "" + member.getGender();
        returnArr[4] = member.getUsername();
        
        return returnArr; // Returns the array
    }
}
