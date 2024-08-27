package librarian;

import com.toedter.calendar.JDateChooser;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import static main.Utilities.userManager;
import member.Member;
import static main.Utilities.lengthChecker;
import static main.Utilities.violationChecker;

/**
 *
 * @author Damian Kluza
 * OneLib
 * Back end of ManageUsersUI
 */

public class ManageUsers {
    /* Updates the given Member with the given information if that information 
       passes checks and is different compared to the original information, will
       return immediately if there is an error (before anything is updated) and 
       then will return only if any updates were done or not at the end of the
       method */
    public static String updateMember(Member member
            , JTextField usernameField, JPasswordField oldPasswordField
            , JPasswordField newPasswordField, JTextField fullNameField
            , JTextField genderField, JDateChooser dobPicker) {
        /* Return string that defaults to returning that nothing was updated, if
           something was updated then this will be set to "Member" and will show
           that something was updated, is returned at the end of the method */
        String returnStr = "No updates";
        
        // Converts some of the text fields into strings
        String username = usernameField.getText();
        String fullName = fullNameField.getText();
        String gender = genderField.getText();
        
        // Converts the new password field to a string
        char [] passwordChars = newPasswordField.getPassword();
        String newPassword = String.valueOf(passwordChars);
        
        /* Converts the old password field to a string (overwrites new password 
           for security) */
        passwordChars = oldPasswordField.getPassword();
        String oldPassword = String.valueOf(passwordChars);
        
        passwordChars = new char [0] ;// Overwrites char array for security
        
        // Gets the Member's current username
        String oldUsername = member.getUsername();

        // Runs checks on the given data
        if (!lengthChecker(username, 250, 1) 
                || !lengthChecker(fullName, 250, 1) 
                || !lengthChecker(gender, 1, 1)) return "Length";
        if (!violationChecker(fullName) || !violationChecker(username) 
                || !violationChecker(gender) 
                || !violationChecker(newPassword) 
                || !violationChecker(oldPassword)) return "Violation";
        if (dobPicker.getDate() == null) return "Invalid Date";
        
        // Converts the date chooser to a LocalDateTime that can be used
        LocalDateTime dob = dobPicker.getDate().toInstant().atZone(
                ZoneId.systemDefault()).toLocalDateTime();
        
        // Makes sure the date of birth isn't in the future/is possible
        if (dob.isAfter(LocalDateTime.now())) return "Invalid "
                + "Date";
        
        /* Checks if both old and new password match the length requirements and
           if so it will run the method to update the user's password and 
           returns what the method returns, if not it will check if anything 
           was entered in the password fields and if something was it will tell 
           the user that it was the wrong length */
        if (lengthChecker(oldPassword, 250, 8) 
                && lengthChecker(newPassword, 250,8)) {
                String methodReturned = userManager.updatePassword(oldPassword
                        , newPassword, oldUsername);
                
                /* Checks whether the method was run successfully (Password 
                   updated) and if so will update the return string to show that
                   a update was done successfully, if not returns the error */
                if (methodReturned.equals("Password updated")) {
                    returnStr = "Member";
                } else {
                    return methodReturned;
                }
        } else if (oldPassword.length() != 0 || newPassword.length() != 0) {
                return "Length";
        }
        
        /* Checks to make sure that the username was edited and if so runs the 
           method to update the username and returns what the method returns */
        if (!username.equals(oldUsername)) {
                String methodReturned = userManager.updateUsername(
                        oldUsername, username);
                
                /* Checks whether the method was run successfully (Username 
                   updated) and if so will update the return string to show that
                   a update was done successfully, if not checks whether the 
                   password was updated, if not then it will just return the 
                   error, if it was updated then it will return the error and 
                   the fact that the password was updated*/
                if (methodReturned.equals("Username updated")) {
                    returnStr = "Member";
                } else if (!returnStr.equals("Member")) {
                    return methodReturned;
                } else {
                    return methodReturned + "; Only Password edited";
                }
            }
        
        /* Checks whether the full name was edited and if so updates it in the 
           member and updates the return string to show that something was 
           updated successfully */
        if (!fullName.equals(member.getFullName())) {
            member.setFullName(fullName);
            returnStr = "Member";
        }
        
        /* Converts gender to a char and then runs the same checks and does the 
           same as the full name if block just for gender instead */
        char g = gender.toUpperCase().charAt(0);
        if (g != member.getGender()) {
            member.setGender(g);
            returnStr = "Member";
        }
        
        /* Runs the same checks and does the same as the full name if block just
           with date of birth instead */
        if (!dob.isEqual(member.getDateOfBirth())) {
            member.setDateOfBirth(dob);
            returnStr = "Member";
        }
        
        /* Checks if any updates were successfully run and if so updates the 
           Member in the database; can use the entered username as checks have 
           been run on it and if it wasn't the same or wasn't updated the method
           wouldn't have gotten this far */
        if (returnStr.equals("Member")) {
            userManager.setMember(member, username);
        }
        
        /* Returns whether a field was successfully updated (Member) or whether 
           nothing was updated (No change) */
        return returnStr;
    }
    
    /* Find the username in the given string and returns it so that it can be 
       used to do opertaions on that user */
    public static String getSelectedUsername(String selected) {
        // Makes sure the string isn't empty
        if (selected == null) return "";
        if (selected.isBlank()) return "";
        
        // Scans the selected given string
        Scanner sc = new Scanner(selected).useDelimiter(" - ");
        
        // Gets the first part of the displayed string (username) and stores it
        String username = sc.next();
        
        sc.close(); // Closes the scanner as it is no longer needed
        
        /* Checks to make sure that the string exists, if it doesn't it returns
           an empty string (to signal that the username wasn't found/gotten) */
        if (username == null) return "";
        return username; // Returns the 1st part of the disp. string (username)
    }
    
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
        
        return userList; // Returns the list of users
    }
    
    /* Searches all the users for the given string query, searches Librarians &
       then Members, copies all that were found and their data to 1 array that 
       is returned that contains all of the users, regardless of type */
    public static String [] searchUsers(String query) {
        /* Searches for the query in the Librarians and then in the Members and
           stores what was found in string arrays */
        String librariansFound [] = searchLibrarians(query);
        String membersFound [] = searchMembers(query);
        
        // Prepares a string array to store both in the same array to return it
        String userList [] = new String[librariansFound.length 
                + membersFound.length];
        
        /* Checks if the arrays have anything in them and if so copies the 
           arrays over into the 1 array that will be returned, if not then it 
           will update the array that will be returned so that it returns that 
           no users were found */
        if (librariansFound.length > 0) {
            System.arraycopy(librariansFound, 0, userList, 0
                    , librariansFound.length);
        } if (membersFound.length > 0) {
            System.arraycopy(membersFound, 0, userList
                    , librariansFound.length, membersFound.length);
        } if (librariansFound.length <= 0 && membersFound.length <= 0) {
            userList = new String [1];
            userList[0] = "No users";
        }
        
        
        return userList; // Returns the array with the list of users found
    }
    
    /* Searches all the Members for the given string query, converts all the 
        Members found from Members to strings in an array using their data */
    private static String [] searchMembers(String query) {
        // Searches for query and loads into array
        Member membersFound [] = userManager.searchMembers(query);
        
        // Prepares array for the string data to be loaded into
        String memberList [] = new String[membersFound.length];
        
        /* Iterates through all the Members that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < memberList.length; i++) {
            Member currMember = membersFound[i];
            memberList[i] = buildMemberListEntry(currMember);
        }
        
        return memberList; // Returns the list of Members found
    }
    
    /* Searches all the Librarians for the given string query, converts all the
       Librarians found from Librarians to strings in an array using their 
       data */
    private static String [] searchLibrarians(String query) {
        // Searches for query and loads into array
        Librarian librariansFound [] = userManager.searchLibrarians(query);
        
        // Prepares array for the string data to be loaded into
        String librarianList [] = new String[librariansFound.length];
        
        /* Iterates through all the Members that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < librarianList.length; i++) {
            Librarian currLibrarian = librariansFound[i];
            librarianList[i] = currLibrarian.getUsername() + " - Librarian";
        }
        
        return librarianList; // Returns the list of Members found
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
