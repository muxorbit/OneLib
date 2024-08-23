package librarian;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import static main.Utilities.userManager;
import member.Member;

/**
 *
 * @author Damian Kluza
 * OneLib
 * Back end of ManageUsersUI
 */

public class ManageUsers {
    /* Gets all the users and their data and puts it in a string array so that
       it can be used to display a list of all the users to the user */
    public static String [] updateUserList() {
        String userList [] = new String[userManager.getNumberLibrarians() 
                + userManager.getNumberMembers()];
        
        /* Iterates through all the librarians in the database, gets their data 
           & formats it, then puts it in the array to be returned */
        for (int i = 0; i < userManager.getNumberLibrarians(); i++) {
            // Gets the Librarian at the curr pos (i)
            Librarian currLibrarian = userManager.getLibrarian(i);
            
            /* Converts & stores that Librarian in the array as a string (just
               stores username and a piece of text that says "Librarian" to 
               make it clear to the user that users with that text are 
               libraians) */
            userList[i] = currLibrarian.getUsername() + " - Librarian";
        }
        
        /* Iterates through all the Members, gets their data, formats it, then
           puts it in the array to be returned*/
        for (int i = 0; i < userManager.getNumberMembers(); i++) {
            // Gets the Member at the current position (i)
            Member currMember = userManager.getMember(i);
            // Converts and stores that Member in the array
            userList[i + userManager.getNumberLibrarians()] 
                    = buildMemberListEntry(currMember);
        }
        
        /* If there are no users it will change the array so that it will 
           display that there are no user to the user */
        if (userList.length == 0) {
            userList = new String [1];
            userList[0] = "No users";
        }
        
        return userList; // Returns the list of users
    }
    
    /* Gets the data from the given Member and formats it into a readable string
       that can be returned to the user later on */
    private static String buildMemberListEntry(Member currMember) {
        // Prepares string that data will be returned in
        String memberListEntry;
        
        // Gets the data from the Member and stores it
        String username = currMember.getUsername();
        String fullName = currMember.getFullName();
        LocalDateTime dateOfBirthDate = currMember.getDateOfBirth();
        String gender = "" + currMember.getGender();
        String numOfLoans = "" + currMember.getHistoryArr().length;
        
        // Converts the date to the user's local date format
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        String dateOfBirth = formatter.format(dateOfBirthDate);
        
        // Formats that data into a readable string
        memberListEntry = username + " - " + fullName + " - " + dateOfBirth 
                + " - " + gender + " - " + numOfLoans;
        
        return memberListEntry; // Returns said string
    }
}
