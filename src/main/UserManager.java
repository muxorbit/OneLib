package main;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import member.*;
import librarian.*;
import static main.Utilities.*;

/**
 *
 * @author muxorbit
 * OneLib
 */

public class UserManager {
    // Variables
    private Member memberArr[];
    private Librarian librarianArr[];
    private int numberMembers, numberLibrarians;

    public UserManager() {
        // Members
        // Loads Members from database
        String empty[] = new String[0];
        ArrayList<ArrayList<String>> DB = main.DatabaseManager.select(
                "tblMembers", empty, 0, false, empty
                , "", empty, "");
        // Prepares variables to store data from database
        memberArr = new Member[DB.size()];
        numberMembers = 0;
        
        // Saves the data from each row into a new Member in memberArr
        for (int i = 0; i < DB.size(); i++) {
            int memberID = Integer.parseInt(DB.get(i).get(0));
            String fN = DB.get(i).get(1);
            LocalDateTime dob = LocalDateTime.parse(DB.get(i).get(
                    2), FROMACCESSFORMATTER);
            char g = DB.get(i).get(3).charAt(0);
            String IDN = DB.get(i).get(4);
            String memberUsername = DB.get(i).get(5);
            String memberPassword = DB.get(i).get(6);
            String hBID[] = stringToArray(DB.get(i).get(7));   
            
            
            memberArr[i] = new Member(memberID, IDN, fN, memberUsername
                     , memberPassword, dob, g, hBID);
            
            numberMembers++; 
        }
        
        
        // Librarians
        // Loads Librarians from database
        ArrayList<ArrayList<String>> LDB = main.DatabaseManager.select(
                "tblLibrarians", empty, 0, false, empty
                , "", empty, "");
        librarianArr = new Librarian[LDB.size()];
        numberLibrarians = 0;
        
        // Saves the data from each row into a new Librarian in librarianArr
        for (int i = 0; i < LDB.size(); i++) {
            int librarianID = Integer.parseInt(LDB.get(i).get(0));
            String librarianUsername = LDB.get(i).get(1);
            String librarianPassword = LDB.get(i).get(2);
            
            librarianArr[i] = new Librarian(librarianID
                    , librarianUsername, librarianPassword);
            
            numberLibrarians++; 
        }
    }

    // Getters
    public Member[] getMemberArr() {
        return memberArr;
    }
    
    public Member getMember(int pos) {
        if (pos < numberMembers && pos >= 0) {
            return memberArr[pos];
        } else return null;
    }

    public Librarian[] getLibrarianArr() {
        return librarianArr;
    }
    
    public Librarian getLibrarian(int pos) {
        if (pos < numberLibrarians && pos >= 0) {
            return librarianArr[pos];
        } else return null;
    }

    public int getNumberMembers() {
        return numberMembers;
    }

    public int getNumberLibrarians() {
        return numberLibrarians;
    }

    // Setters
    public void setMemberArr(Member[] mArr) {
        this.memberArr = mArr;
        saveMembers();
    }
    
    public void setMember(Member member, String username) {
        int pos = findMemberUnamePos(username);
        this.memberArr[pos] = member;
        saveMembers();
    }

    public void setLibrarianArr(Librarian[] lArr) {
        this.librarianArr = lArr;
        saveLibrarians();
    }

    @Override
    public String toString() {
        return "UserManager:\nmemberArr = " + Arrays.toString(memberArr) 
                + "\nlibrarianArr = " + Arrays.toString(librarianArr) 
                + "\nnumberMembers = " + numberMembers + "\nnumberLibrarians = "
                + numberLibrarians;
    }
    
    // Adds a new member with the required information; Pword passed is hashed
    public void addMember(int mID, String fN, LocalDateTime dob, char g
            , String IDN, String uname, String pword, String hBID[]) {
        if (checkUsername(uname)) return;
        if (findMemberIDPos(mID) != -1) return;
        
        // Creates temp bigger array (so can add another entry to the array)
        Member temp [] = new Member[numberMembers + 1];
        // Moves the exisitng members to the new array
        System.arraycopy(memberArr, 0, temp, 0
                , numberMembers);
        
        g = Character.toUpperCase(g); // Stores gender in uppercase
        
        // Adds the new entry
        temp[numberMembers] = new Member(mID, IDN, fN, uname, pword, dob, g
                , hBID);
        numberMembers++; // Update to include new member
        
        memberArr = temp; // Saves temporary array into the normal array
        saveMembers();
    }
    
    // Adds a new librarian with the required info; Pword passed is hashed
    public void addLibrarian(int lID, String uname, String pword) {
        if (checkUsername(uname)) return;
        if (findLibrarianIDPos(lID) != -1) return;
        
        // Creates temp bigger array (so can add another entry to the array)
        Librarian temp [] = new Librarian[numberLibrarians + 1];
        // Moves the exisitng librarians to the new array
        System.arraycopy(librarianArr, 0, temp, 0
                , numberLibrarians);
        
        // Adds the new entry
        temp[numberLibrarians] = new Librarian(lID, uname, pword);
        numberLibrarians++; // Update to include new librarian
        
        librarianArr = temp; // Saves temporary array into the normal array
        saveLibrarians();
    }
    
    // Removes the Member at the given pos
    public void removeMember(int pos) {
        // Checks if the position is valid, if not leaves the method
        if (pos >= numberMembers || pos < 0) {
            return;
        }
        
        // Removes any history entries that reference this MEMBER
        historyManager.removeMemberHistory(memberArr[pos].getMemberID());
        
        numberMembers--; // Update to reflect removal
        // Creates a temporary array to store a smaller version of the array
        Member memberArrTemp[] = new Member[numberMembers];
        
        // Moves from old to new array (excluding one to be deleted)
        for (int i = 0; i < memberArr.length; i++) {
            if (i < pos) memberArrTemp[i] = memberArr[i];
            if (i > pos) memberArrTemp[i - 1] = memberArr[i];
        }
        
        // Saves the temporary array to the new array
        memberArr = memberArrTemp;
        saveMembers();
    }
    
    // Removes the Librarian at the given pos
    public void removeLibrarian(int pos) {
        if (pos >= numberLibrarians || pos < 0) {
            return;
        }
        
        numberLibrarians--; 
        Librarian librarianArrTemp[] = new Librarian[numberLibrarians];
        
        for (int i = 0; i < librarianArr.length; i++) {
            if (i < pos) librarianArrTemp[i] = librarianArr[i];
            if (i > pos) librarianArrTemp[i - 1] = librarianArr[i];
        }
        
        librarianArr = librarianArrTemp;
        saveLibrarians();
    }
    
    /* Adds the given historyID to the member with the given memberID's array of
       history entries */
    public void addHistoryEntryToMember(int historyID, int memberID) {
        // Gets the member's position in the array
        int pos = findMemberIDPos(memberID);
        
        // Adds a new history entry to it
        memberArr[pos].addMemberHistoryEntry(historyID + "");
        saveMembers(); // Saves the changes
    }
    
    /* Deletes the bookID from the history of all the members in the array and 
       then saves the changes to the database */
    public void removeBookHistory(int bookID) {
        // Iterates through each member in the array
        for (Member memberArr1 : memberArr) {
            // Removes the bookID from the Member's history if it contains it
            memberArr1.removeBookHistory(bookID);
        }
        
        saveMembers(); // Saves the changes to the database
    }
    
    /* Resets the history for all the members in the array and then saves it to
       the database */
    public void resetHistoryAll() {
        // Iterates through each member in the array
        for (Member memberArr1 : memberArr) {
            memberArr1.resetHistory(); // Resets the history for the curr mem
        }
        
        saveMembers(); // Saves the changes to the database
    }
    
    // Searches memberArr for the given query
    public Member[] searchMembers(String query) {
        // Creates temp array with max possible members could be found
        Member[] temp = new Member[numberMembers];
        int tempNumMembers = 0; // Counts no. members found
        
        // Searches for the data
        for (int i = 0; i < numberMembers; i++) {
            // toLowerCase so that results will be case sensitive
            String data = memberArr[i].toString().toLowerCase();
            // Checks if the query contains the forbidden char & leaves if so
            if (query.contains("^")) return null;
            if (data.contains(query.toLowerCase())) {
                temp[tempNumMembers] = memberArr[i];
                tempNumMembers++;
            }
        }
        
        // Creates smaller array with just the number of members found
        Member[] returnArr = new Member[tempNumMembers];
        // Moves to the new array
        System.arraycopy(temp, 0, returnArr, 0
                , tempNumMembers);
        return returnArr;
    }
    
    // Searches librarianArr for the given query
    public Librarian[] searchLibrarians(String query) {
        Librarian[] temp = new Librarian[numberLibrarians];
        int tempNumLibrarians = 0;
        
        // Searches
        for (int i = 0; i < numberLibrarians; i++) {
            // toLowerCase so that results will be case sensitive
            String data = librarianArr[i].toString().toLowerCase();
            // Checks for the forbidden char
            if (query.contains("^")) return null;
            if (data.contains(query.toLowerCase())) {
                temp[tempNumLibrarians] = librarianArr[i];
                tempNumLibrarians++;
            }
        }
        
        // Creates smaller array
        Librarian[] returnArr = new Librarian[tempNumLibrarians];
        // Moves to smaller array
        System.arraycopy(temp, 0, returnArr, 0
                , tempNumLibrarians);
        return returnArr;
    }
    
    // Finds the first available memberID
    public int findAvailableMemberID() {
        int availableID = 0; // Starts at lowest possible number
        // Checks if the current ID is being used, if so checks the next ID
        while (findMemberIDPos(availableID) != -1) {
            availableID++;
        }
        // After finds one that isn't used it returns it
        return availableID;
    }
    
    // Find the first available librariianID
    public int findAvailableLibrarianID() {
        int availableID = 0; 
        while (findLibrarianIDPos(availableID) != -1) {
            availableID++;
        }
        return availableID;
    }
    
    // Finds the position of the given username in memberArr; -1 means not found
    public int findMemberUnamePos(String uname) {
        // Runs some checks to make sure that it is a valid username
        if (uname == null) return -1;
        if (uname.isBlank()) return -1;
        
        // Checks whether a member has used it
        for (int i = 0; i < numberMembers; i++) {
            String data = memberArr[i].getUsername();
            if (data.equalsIgnoreCase(uname)) {
                return i;
            }
        }
        return -1;
    }
    
    // Find the position of the given username in librarianArr
    public int findLibrarianUnamePos(String uname) {
        // Runs some checks to make sure that it is a valid username
        if (uname == null) return -1;
        if (uname.isBlank()) return -1;
        
        // Checks whether a librarian has used it
        for (int i = 0; i < numberLibrarians; i++) {
            String data = librarianArr[i].getUsername();
            if (data.equalsIgnoreCase(uname)) {
                return i;
            }
        }
        return -1;
    }
    
    /* Gets the position of the given Member's username and then gets the Member
       at that position's memberID and returns it */
    public int findMemberUsernameID(String username) {
        int pos = findMemberUnamePos(username);
        return memberArr[pos].getMemberID();
    }
    
    // Finds the position of the given memberID; -1 means it wan't found
    public int findMemberIDPos(int ID) {
        for (int i = 0; i < numberMembers; i++) {
            int data = memberArr[i].getMemberID();
            if (data == ID) {
                return i;
            }
        }
        return -1;
    }
    
    // Find the pos of the given librarianID
    public int findLibrarianIDPos(int ID) {
        for (int i = 0; i < numberLibrarians; i++) {
            int data = librarianArr[i].getLibrarianID();
            if (data == ID) {
                return i;
            }
        }
        return -1;
    }
    
    /* Checks if valid and then changes the user's username; returns a string to
       communicate with the method that calls it (to tell what went wrong if
       something goes wrong */
    public String updateUsername(String old, String newUname) {
        // Makes sure the old username exists, and the new username isn't used
        if (!checkUsername(old) || checkUsername(newUname)) {
            return "Used";
        }
        
        /* Makes sure the new username doesn't violate any rules for usernames
           including the specific rule that it can't have spaces */
        if (!violationChecker(newUname) || newUname
                .contains(" ")) return "Violation; Username";
        
        // Checks if the user is a Member or a Librarian & updates accordingly
        if (checkUserType(old).equalsIgnoreCase("Member")) {
            memberArr[findMemberUnamePos(old)].setUsername(
                    newUname);
            saveMembers();
        } else if (checkUserType(old).equalsIgnoreCase(
                "Librarian")) {
            librarianArr[findLibrarianUnamePos(old)].setUsername(
                    newUname);
            saveLibrarians();
        }
        
        return "Updated; Username"; // Returns that the operation was successful
    }
    
    /* Checks if valid and then changes the user's password; returns a string to
       communicate with the method that calls it (to tell what went wrong if
       something goes wrong */
    public String updatePassword(String oldPassword, String newPassword
            , String username) {
        /* Makes sure the new password isn't violating rules, with a specical 
           rule for passwords where it can't have a space & isn't the same as
           the old password; Doesn't use normal violation checker as it block 
           many special characters that should be used in password and it is
           not needed as the password is hashed before being saved to the DB */
        if (newPassword.contains(" ") || oldPassword.contains(" ")) {
            return "Violation; Password";
        }
        if (oldPassword.equals(newPassword)) return "Same";
        
        // Checks if the user is a Member or a Librarian & updates accordingly
        if (checkUserType(username).equals("Member")) {
            /* Runs the method to update the Member's password and stores what
               it returns */
            String message = memberArr[findMemberUnamePos(username)]
                    .updatePassword(oldPassword, newPassword);
            
            // If the password was updated save the changes to the database
            if (message.equals("Password updated")) saveMembers();
            return message; // Returns what the method returned
        } else if (checkUserType(username).equals("Librarian")) {
            /* Runs the method to update the Member's password and stores what
               it returns */
            String message =  librarianArr[findLibrarianUnamePos(username)]
                    .updatePassword(oldPassword, newPassword);
            
            // If the password was updated save the changes to the database
            if (message.equals("Password updated")) saveLibrarians();
            return message; // Returns what the method returned
        }
        
        return "Password updated"; // Returns that the operation was successful
    }
    
    // Checks what type a user is based on their username
    public String checkUserType(String uname) {
        if (!checkUsername(uname)) return "";
        // Checks whether a member has used it
        for (int i = 0; i < numberMembers; i++) {
            String data = memberArr[i].getUsername();
            if (data.equalsIgnoreCase(uname)) {
                return "Member";
            }
        }
        
        // Checks whether a librarian has used it
        for (int i = 0; i < numberLibrarians; i++) {
            String data = librarianArr[i].getUsername();
            if (data.equalsIgnoreCase(uname)) {
                return "Librarian";
            }
        }
        return "";
    }
    
    // Checks whether the given password is correct for the given username
    public boolean checkPassword(String uname, String pword) {
        if (!checkUsername(uname)) return false; // Checks if username exists
        int pos = findMemberUnamePos(uname); // Gets position of mem with uname
        
        // Checks if Member with username was found
        if (pos == -1) { // If not
            pos = findLibrarianUnamePos(uname); // Gets pos of lib with uname
            if (pos == -1) return false; // If not found, leaves as none with it
            
            // Returns whether the password was correct
            return librarianArr[pos].checkPassword(pword);
        } else { // If Member was found
            return memberArr[pos].checkPassword(pword);
        }
    }
    
    // Checks whether the given username has been used; case insensitive
    private boolean checkUsername(String uname) {
        // Checks whether a member has used it
        for (int i = 0; i < numberMembers; i++) {
            String data = memberArr[i].getUsername();
            if (data.equalsIgnoreCase(uname)) {
                return true;
            }
        }
        
        // Checks whether a librarian has used it
        for (int i = 0; i < numberLibrarians; i++) {
            String data = librarianArr[i].getUsername();
            if (data.equalsIgnoreCase(uname)) {
                return true;
            }
        }
        return false; // If neither has then returns that it hasn't  been used
    }
    
    // Saves memberArr to the database
    private void saveMembers() {
        // Deletes all current entries
        main.DatabaseManager.delete("tblMembers", "");
        
        // Saves each entry in the array
        for (int i = 0; i < numberMembers; i++) {
            // Creates an empty array to show that all columns will be entered
            String columns [] = new String [0];
            
            // Values to be inserted
            String values [] = new String [8];
            values[0] = "" + memberArr[i].getMemberID();
            values[1] = memberArr[i].getFullName();
            values[2] = OUTPUTFORMATTER.format(
                    memberArr[i].getDateOfBirth()); 
            values[3] = "" + memberArr[i].getGender();
            values[4] = memberArr[i].getIDNumber();
            values[5] = memberArr[i].getUsername();
            values[6] = memberArr[i].getPassword();
            values[7] = Arrays.toString(memberArr[i].getHistoryArr());
            
            String valueTypes [] = {"int", "String", "Date", "String", "String"
                    , "String", "String", "String"};
            
            // Inserts data into database
            main.DatabaseManager.insert("tblMembers", columns, values
                    , valueTypes, "");
        }
    }
    
    // Saves librarianArr
    private void saveLibrarians() {
        // Deletes all current entries
        main.DatabaseManager.delete("tblLibrarians", "");
        
        // Saves array
        for (int i = 0; i < numberLibrarians; i++) {
            
            // Inserting all columns
            String columns [] = new String [0];
            
            // Values to be inserted
            String values [] = new String [3];
            values[0] = "" + librarianArr[i].getLibrarianID();
            values[1] = librarianArr[i].getUsername();
            values[2] = librarianArr[i].getPassword();
            
            String valueTypes [] = {"int", "String", "String"};
            
            // Inserts
            main.DatabaseManager.insert("tblLibrarians", columns, values
                    , valueTypes, "");
        }
    }
}
