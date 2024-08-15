package member;

import java.time.LocalDateTime;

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
            LocalDateTime dob, char g, String hBID[], String[] statsArr) {
        this.memberID = ID;
        this.IDNumber = IDN;
        this.fullName = fN;
        this.username = uname;
        this.password = pword;
        this.dateOfBirth = dob;
        this.gender = g;
        this.historyArr = hBID;
        this.statisticsArr = statsArr;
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
        this.memberID = memberID;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setDateOfBirth(LocalDateTime dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setGender(char gender) {
        this.gender = gender;
    }

    public void setUsername(String username) {
        this.username = username;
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
        return "Member:\nmemberID= " + memberID + "\nIDNumber= " + IDNumber 
                + "\nfullName= " + fullName + "\nusername= " + username 
                + "\ndateOfBirth= " + dateOfBirth + "\ngender= " + gender 
                + "\nstatisticsArr= " + statisticsArr + "\nhistoryArr= " 
                + historyArr;
    }
    
    public void addMemberHistoryEntry(String hE) {
        // Creates a new array to store old data & new data (inc size)
        String tempArr[] = new String[historyArr.length + 1];
        for (int i = 0; i < historyArr.length; i++) {
            tempArr[i] = historyArr[i];
        }
        tempArr[historyArr.length] = hE;
        historyArr = tempArr;
        
        // Puts the array into a string that can be stored in the database
        String [] changes = new String [1];
        changes[1] = "MemberHistoryBookID=\"{";
        for (int i = 0; i < tempArr.length; i++) {
            changes[1] += tempArr[i] + ", ";
        }
        changes[1] = changes[1].substring(0, changes[1].length() - 3);
        changes[1] += "}\"";
        String conditions = "WHERE MemberID=" + memberID;
        
        // Updates the user's data in the database
        main.DatabaseManager.update("tblMembers", changes, conditions);
    }
    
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
        if (pos == -1) {
            return;
        }
        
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
        changes[1] = "MemberHistoryBookID=\"{";
        
        for (int i = 0; i < tempArr.length; i++) {
            changes[1] += tempArr[i] + ", ";
        }
        
        changes[1] = changes[1].substring(0, changes[1].length() - 3);
        changes[1] += "}\"";
        String conditions = "WHERE MemberID=" + memberID;
        
        main.DatabaseManager.update("tblMembers", changes, conditions);
    }
    
    public void resetHistory() {
        // Resets the variable
        historyArr = new String[0];
        
        // And saves the change to the database
        String changes[] = new String[1];
        changes[0] = "MemberHistoryBookID=\"{}\"";
        String conditions = "WHERE MemberID=" + memberID;
        main.DatabaseManager.update("tblMembers", changes, conditions);
    }
    
    /* Method to do this here as password is a private field and therefore can't
       be checked from outside this class and will need a method to start the
       check in the class */
    public boolean checkPassword(String given) {
        return main.Hasher.verifyString(given, password);
    }
    
    // Updates the user's password to the given password if the given old 
    // password is correct
    public void updatePassword(String old, String updated) {
        // Makes sure the given password is the correct password
        if (checkPassword(old) == true) {
            // Generates a new hash for the updated password
            password = main.Hasher.hashString(updated);
            
            String changes[] = new String[1];
            changes[0] = "MemberPassword=\"" + password + "\"";
            String conditions = "WHERE MemberID=" + memberID;
            main.DatabaseManager.update("tblMembers", changes,
                    conditions);
        }
    }
    
    public void updateStatistics() {
        // TO DO LATER (Lack of things to reference (HistoryEntry, 
        // HistoryManager, Book, BookManager etc.)
    }
}
