package member;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import obj.*;
import static main.Utilities.*;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class Member {
    // Variables
    private int memberID;
    private String fullName, username, password, IDNumber;
    private LocalDateTime dateOfBirth;
    private char gender;
    private String[] statisticsArr, historyArr;
    

    // Constructor
    public Member(int ID, String IDN, String fN, String uname, String pword,
            LocalDateTime dob, char g, String hBID[]) {
        this.memberID = ID;
        this.IDNumber = IDN;
        this.fullName = fN;
        this.username = uname;
        this.password = pword;
        this.dateOfBirth = dob;
        this.gender = g;
        this.historyArr = hBID;
        this.statisticsArr = calcStatistics(hBID);
    }

    // Getters
    public int getMemberID() {
        return memberID;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDateTime getDateOfBirth() {
        return dateOfBirth;
    }

    public char getGender() {
        return gender;
    }

    public String getIDNumber() {
        return IDNumber;
    }

    public String getUsername() {
        return username;
    }

    public String[] getHistoryArr() {
        return historyArr;
    }

    public String[] getStatisticsArr() {
        return statisticsArr;
    }

    // Setters
    public void setMemberID(int memberID) {
        int oldMemberID = this.memberID;
        this.memberID = memberID;
        String changes[] = new String[1];
        changes[0] = "MemberID=" + memberID;
        String conditions = "WHERE MemberID=" + oldMemberID;
        main.DatabaseManager.update("tblMembers", changes,
                conditions);
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
        String changes[] = new String[1];
        changes[0] = "MemberFullName=\"" + fullName + "\"";
        String conditions = "WHERE MemberID=" + memberID;
        main.DatabaseManager.update("tblMembers", changes,
                conditions);
    }

    public void setDateOfBirth(LocalDateTime dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
        // Formatter for access's insert format
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy"
                + " hh:mm:ss a");
        
        String changes[] = new String[1];
        changes[0] = "MemberDateOfBirth=#" + dtf.format(dateOfBirth) 
                + "#";
        String conditions = "WHERE MemberID=" + memberID;
        main.DatabaseManager.update("tblMembers", changes,
                conditions);
    }

    public void setGender(char gender) {
        this.gender = gender;
        String changes[] = new String[1];
        changes[0] = "MemberGender=\"" + gender + "\"";
        String conditions = "WHERE MemberID=" + memberID;
        main.DatabaseManager.update("tblMembers", changes,
                conditions);
    }

    public void setUsername(String username) {
        this.username = username;
        String changes[] = new String[1];
        changes[0] = "MemberUsername=\"" + username + "\"";
        String conditions = "WHERE MemberID=" + memberID;
        main.DatabaseManager.update("tblMembers", changes,
                conditions);
    }

    public String getPassword() {
        return password;
    }

    public void setStatisticsArr(String[] statisticsArr) {
        this.statisticsArr = statisticsArr;
    }

    // Outputs all the variables excluding the password variable for security
    // reasons
    @Override
    public String toString() {
        return memberID + "^" + IDNumber + "^" + fullName + "^" + username + "^"
                + dateOfBirth + "^" + gender + "^" + historyArr.length;
    }
    
    // Adds a new history entry to the Member's history
    public void addMemberHistoryEntry(String hE) {
        // Makes sure history entry isn't in the array already
        for (int i = 0; i < historyArr.length; i++) {
            if (hE.equalsIgnoreCase(historyArr[i])) return;
        }
        
        // Creates a new array to store old data & new data (inc size)
        String tempArr[] = new String[historyArr.length + 1];
        for (int i = 0; i < historyArr.length; i++) {
            tempArr[i] = historyArr[i];
        }
        tempArr[historyArr.length] = hE;
        historyArr = tempArr;
        
        // Puts the array into a string that can be stored in the database
        String [] changes = new String [1];
        changes[0] = "MemberHistoryBookID=\"[";
        for (int i = 0; i < tempArr.length; i++) {
            changes[0] += tempArr[i] + ", ";
        }
        changes[0] = changes[0].substring(0, changes[0].length() - 2);
        changes[0] += "]\"";
        String conditions = "WHERE MemberID=" + memberID;
        
        // Updates the user's data in the database
        main.DatabaseManager.update("tblMembers", changes, conditions);
        updateStatistics();
    }
    
    // Removes a specific history entry from a Member's history
    public void removeMemberHistoryEntry(String ID) {
        // Finds the position of the given ID in the array & stores it
        int pos = -1;
        for (int i = 0; i < historyArr.length; i++) {
            if (historyArr[i].equalsIgnoreCase(ID)) {
                pos = i;
            }
        }
        
        // Leaves the method before doing anything if the ID isn't found in the
        // array
        if (pos == -1) return;
        
        // Creates a temp array to store the smaller array
        String tempArr[] = new String[historyArr.length - 1];
        
        // Shifts everything up one, deleting the id
        for (int i = pos; i < historyArr.length - 1; i++) {
            historyArr[i] = historyArr[i + 1];
        }
        
        // Saves everything into the new array
        for (int i = 0; i < tempArr.length; i++) {
            tempArr[i] = historyArr[i];
        }
        
        // Overrides the old array with the new smaller array
        historyArr = tempArr;
        
        // Stores the change
        String [] changes = new String [1];
        changes[0] = "MemberHistoryBookID=\"[";
        
        for (int i = 0; i < tempArr.length; i++) {
            changes[0] += tempArr[i] + ", ";
        }
        
        changes[0] = changes[0].substring(0, changes[0].length() - 2);
        changes[0] += "]\"";
        String conditions = "WHERE MemberID=" + memberID;
        
        main.DatabaseManager.update("tblMembers", changes, conditions);
        updateStatistics();
    }
    
    // Deletes all the users history entries (only user facing)
    public void resetHistory() {
        // Resets the variable
        historyArr = new String[0];
        updateStatistics();
        
        // And saves the change to the database
        String changes[] = new String[1];
        changes[0] = "MemberHistoryBookID=\"[]\"";
        String conditions = "WHERE MemberID=" + memberID;
        main.DatabaseManager.update("tblMembers", changes, conditions);
    }
    
    // Method to check password of user, can do outside, here for convenience
    public boolean checkPassword(String given) {
        return main.Hasher.verifyString(given, password);
    }
    
    // Updates the user's password to the given password if the given old 
    // password is correct
    public String updatePassword(String old, String updated) {
        // Makes sure the given password is the correct password
        if (checkPassword(old) != true) return "Incorrect"; 
        else {
            // Generates a new hash for the updated password
            password = main.Hasher.hashString(updated);
            
            String changes[] = new String[1];
            changes[0] = "MemberPassword=\"" + password + "\"";
            String conditions = "WHERE MemberID=" + memberID;
            main.DatabaseManager.update("tblMembers", changes,
                    conditions);
            return "Password updated";
        }
    }
    
    // Public facing interface to update the Member's stats using calcStatistics
    public void updateStatistics() {
        statisticsArr = calcStatistics(historyArr);
    }
    
    private String [] calcStatistics(String[] hArr) {
        // Common variable
        String returnArr [] = new String [50];
        
        // Variables
        int noBorrowed [] = new int[25];
        long totalTimeBorrowed [] = new long [25]; // Ave. length
        int numBooksCheckedIn [] = new int [25]; // Ave. length
        
        // Assigns starting value of 0 to initialise vars
        for (int i = 0; i < 25; i++) {
            totalTimeBorrowed[i] = 0;
            numBooksCheckedIn[i] = 0;
            noBorrowed[i] = 0;
        }
        
        // Number of books borrowed per genre
        noBorrowed = calcNumBorrowed(hArr, noBorrowed);
        
        // Transfers first half into array that will be returned
        for (int i = 0; i < noBorrowed.length; i++) {
            returnArr[i] = "" + noBorrowed[i];
        }
        
        // Calcs ave. length between loans per genre
        String lengthBorrowed [] = calcLengths(hArr, totalTimeBorrowed
                , numBooksCheckedIn);
        
        // Moves second half into array to be returned
        for (int i = 25; i < lengthBorrowed.length + 25; i++) {
            returnArr[i] = lengthBorrowed[i - 25];
        }
        
        return returnArr; // Returns all statistics
    }
    
    // Calcs the number of books borrowed per genre and returns it in an array
    private int [] calcNumBorrowed(String hArr [], int noBorrowed []) {
        /* Goes through each history entry pos, gets the entry, then which book
        it is, adds a book to the "All" counter and then goes through each
        genre until it matches the genre of the book and then it adds one to
        that genres counter */
        for (String hArr1 : hArr) {
            int pos = Integer.parseInt(hArr1);
            HistoryEntry histEnt = historyManager.getEntry(pos); // Get entry
            Book book = bookManager.getBook(histEnt.getBookID()); // Get book
            noBorrowed[0]++; // Inc "All" counter
            
            // Goes through each genre
            for (int j = 1; j < noBorrowed.length; j++) {
                if (book.getGenre().equalsIgnoreCase(genreArr[j - 1])) {
                    noBorrowed[j]++; // Inc genre counter
                }
            }
        }
        
        return noBorrowed; // Returns no. books borrowed per genre
    }
    
    // Calcs ave. length between loans per genre and returns them in a str array
    private String [] calcLengths(String hArr[], long totalTimeBorrowed []
            , int numBooksCheckedIn []) {
        String lengthBorrowed [] = new String[25];
        
        /* Goes through hArr, gets the entry & book, checks if it has been
        checked in & if so calcs how many secs it was borrowed for, adds it
        to the global total, inc the tot. num books checked in, finds its
        genre & adds it to the genre's time counter & no. checked in books */
        for (String hArr1 : hArr) {
            int pos = Integer.parseInt(hArr1);
            HistoryEntry histEnt = historyManager.getEntry(pos);
            Book book = bookManager.getBook(histEnt.getBookID());
            
            /* Checks if the history entry has been checked back in & if so it
               calculates how much time it was out for and adds it to the 
               corresp. vars */
            if (histEnt.getBookStatus()) {
                // How long out for in seconds
                long totalSeconds = ChronoUnit.SECONDS.between(
                        histEnt.getCheckOutDate()
                        , histEnt.getCheckInDate());
            
                totalTimeBorrowed[0] += totalSeconds; // Adds to total
                numBooksCheckedIn[0]++; // Incs total num books checked in
            
                /* Goes through each genre till matches genre and adds to that 
                   genre's counters */
                for (int j = 1; j < totalTimeBorrowed.length; j++) {
                    if (book.getGenre().equals(genreArr[j - 1])) {
                        if (histEnt.getBookStatus()) {
                            totalTimeBorrowed[j] += totalSeconds;
                            numBooksCheckedIn[j]++;
                        }
                    }
                }
            }
        }
        
        /* Checks if there were any books checked in for each genre & if so,
           gets the ave of the time it was borrowed for, & convs. it to days,
           mins, secs, if none were checked in then sets it to 0d (inc tot.) */
        for (int i = 0; i < totalTimeBorrowed.length; i++) {
            /* Makes sure that the genre had time that a book was checked out 
               for (to avoid div by 0 errors) */
            if (numBooksCheckedIn[i] != 0) {
                long aveTotalSeconds = totalTimeBorrowed[i] / numBooksCheckedIn[i];
                long aveTotalMinutes = aveTotalSeconds / 60;
                long aveTotalHours = aveTotalMinutes / 60;
                long aveTotalDays = aveTotalHours / 24;
            
                long aveSeconds = aveTotalSeconds % 60;
                long aveMinutes = aveTotalMinutes % 60;
                long aveHours = aveTotalHours % 24;
        
                lengthBorrowed[i] = "" + aveTotalDays + "d " + aveHours + "h " 
                        + aveMinutes + "m " + aveSeconds + "s";
            } else {
                lengthBorrowed[i] = "0d";
            }
        }
        
        return lengthBorrowed;
    }
}
