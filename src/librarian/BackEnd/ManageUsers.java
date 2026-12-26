package librarian.backEnd;

// Imports
import com.toedter.calendar.JDateChooser;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import librarian.Librarian;
import static main.Utilities.containsDigits;
import static main.Utilities.userManager;
import member.Member;
import static main.Utilities.lengthChecker;
import static main.Utilities.violationChecker;

/**
 *
 * @author muxorbit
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
        // Checks lengths
        if (!lengthChecker(username, 250, 1)) {
            return "Length; Username";
        }
        if (!lengthChecker(fullName, 250, 1)) {
            return "Length; Full name";
        } 
        if (!lengthChecker(gender, 1, 1)) return "Length; Gender";
        
        // Checks for symbol violations
        if (!violationChecker(fullName)) return "Violation; Full name";
        if (!violationChecker(username)) return "Violation; Username";
        if (!violationChecker(gender)) return "Violation; Gender";
        
        // Checks for number violations
        if (containsDigits(fullName)) return "Number violation; Full "
                + "name";
        if (containsDigits(gender)) return "Number violation; Gender";
        
        if (dobPicker.getDate() == null) return "Invalid; Date entered";
        
        // Converts the date chooser to a LocalDateTime that can be used
        LocalDateTime dob = dobPicker.getDate().toInstant().atZone(
                ZoneId.systemDefault()).toLocalDateTime();
        
        // Makes sure the date of birth isn't in the future/is possible
        if (dob.isAfter(LocalDateTime.now())) return "Invalid; Date "
                + "entered";
        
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
                if (methodReturned.equals("Updated; Password")) {
                    returnStr = "Member";
                } else {
                    return methodReturned;
                }
        } else if (oldPassword.length() != 0 || newPassword.length() != 0) {
                return "Length; Password";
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
                if (methodReturned.equals("Updated; Username")) {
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
    
    /* Gets all the users and their data and puts it in a 2D string array so 
       that it can be used to display a table of all the users to the user */
    public static String [][] updateUserTable() {
        // Prepares a 2D array to store all the users for the table
        String userList [][] = new String [userManager.getNumberLibrarians() 
                + userManager.getNumberMembers()][6];
        
        /* Iterates through all the Librarians in the database, gets their data 
           & formats it, then puts it in the array to be returned */
        for (int i = 0; i < userManager.getNumberLibrarians(); i++) {
            // Gets the Librarian at the curr pos (i)
            Librarian currLibrarian = userManager.getLibrarian(i);
            
            // Converts and stores that Librarian in the array
            userList[i] = buildLibrarianTableEntry(currLibrarian);
        }
        
        /* Iterates through all the Members, gets their data, formats it, then
           puts it in the array to be returned */
        for (int i = 0; i < userManager.getNumberMembers(); i++) {
            // Gets the Member at the current position (i)
            Member currMember = userManager.getMember(i);
            
            // Converts and stores that Member in the array
            userList[i + userManager.getNumberLibrarians()] 
                    = buildMemberTableEntry(currMember);
        }
        
        return userList; // Returns the 2D array for the table
    }
    
    /* Searches all the users for the given string query, searches Librarians &
       then Members, copies all that were found and their data to a 2D array 
       that is returned that contains all of the users, regardless of type */
    public static String [][] searchUsers(String query) {
        /* Searches for the query in the Librarians and then in the Members and
           stores what was found in 2D string arrays */
        String librariansFound [][] = searchLibrarians(query);
        String membersFound [][] = searchMembers(query);
        
        // Prepares a string array to store both in the same array to return it
        String userList [][] = new String[librariansFound.length 
                + membersFound.length][6];
        
        /* Checks if the arrays have anything in them and if so copies the 
           arrays over into the 1 array that will be returned */
        if (librariansFound.length > 0) {
            System.arraycopy(librariansFound, 0, userList, 0
                    , librariansFound.length);
        } if (membersFound.length > 0) {
            System.arraycopy(membersFound, 0, userList
                    , librariansFound.length, membersFound.length);
        } 
        
        return userList; // Returns the array with the table of users found
    }
    
    /* Searches all the Members for the given string query, converts all the 
        Members found from Members to string arrays in an array using their data
    */
    private static String [][] searchMembers(String query) {
        // Searches for query and loads into array
        Member membersFound [] = userManager.searchMembers(query);
        
        // Allows user to search user type
        if ("Members".contains(query)) {
            membersFound = userManager.getMemberArr();
        }
        
        // Prepares array for the string data to be loaded into
        String memberList [][] = new String[membersFound.length][6];
        
        /* Iterates through all the Members that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < memberList.length; i++) {
            Member currMember = membersFound[i];
            memberList[i] = buildMemberTableEntry(currMember);
        }
        
        return memberList; // Returns the list of Members found
    }
    
    /* Searches all the Librarians for the given string query, converts all the
       Librarians found from Librarians to string arrays in an array using their 
       data */
    private static String [][] searchLibrarians(String query) {
        // Searches for query and loads into array
        Librarian librariansFound [] = userManager.searchLibrarians(query);
        
        // Allows user to search user type
        if ("Librarians".contains(query)) {
            librariansFound = userManager.getLibrarianArr();
        }
        
        // Prepares array for the string data to be loaded into
        String librarianList [][] = new String[librariansFound.length][6];
        
        /* Iterates through all the Members that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < librarianList.length; i++) {
            Librarian currLibrarian = librariansFound[i];
            librarianList[i] = buildLibrarianTableEntry(currLibrarian);
        }
        
        return librarianList; // Returns the list of Members found
    }
    
    /* Gets the data from the given Member and formats it into a string array
       that can be returned to the user in a table later on */
    private static String [] buildMemberTableEntry(Member currMember) {
        // Prepares string array that data will be returned in
        String [] memberTableEntry = new String [6];
        
        // Saves user type
        memberTableEntry[0] = "Member";
        
        // Gets the data from the Member and stores it
        memberTableEntry[1] = currMember.getUsername();
        memberTableEntry[2] = currMember.getFullName();
        LocalDateTime dateOfBirthDate = currMember.getDateOfBirth();
        memberTableEntry[4] = "" + currMember.getGender();
        memberTableEntry[5] = "" + currMember.getHistoryArr().length;
        
        // Converts the date to the user's local date format and stores it
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        memberTableEntry[3] = formatter.format(dateOfBirthDate);
        
        return memberTableEntry; // Returns said string array
    }
    
    /* Gets the data from the given Librarian and formats it into a string array
       that can be returned to the user in a table later on (Only user type and
       username, all other fields are empty) */
    private static String [] buildLibrarianTableEntry(Librarian currLibrarian) {
        // Prepares string array that data will be returned in
        String [] librarianTableEntry = new String [6];
        
        /* Converts & stores that Librarian in the array as a string array 
           (just stores user type and username, all other fields are left
           empty) */
        librarianTableEntry[0] = "Librarian";
        librarianTableEntry[1] = currLibrarian.getUsername();
            
        // Sets the rest of the field to empty as only Members use them
        for (int j = 2; j < librarianTableEntry.length; j++) {
            librarianTableEntry[j] = "";
        }
            
        return librarianTableEntry; // Returns string array with data
    }
    
}
