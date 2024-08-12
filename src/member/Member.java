package member;

import com.password4j.Argon2Function;
import com.password4j.Hash;
import com.password4j.Password;
import com.password4j.types.Argon2;
import java.time.LocalDate;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class Member {
    // Variables
    private int memberID, IDNumber;
    private String fullName, username, password;
    private LocalDate dateOfBirth;
    private char gender;
    private String[] statisticsArr, historyArr;
    

    // Constructor
    public Member(int ID, int IDN, String fN, String uname, String pword,
            LocalDate dob, char g, String hBID[], String[] statsArr) {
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

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public char getGender() {
        return gender;
    }

    public int getIDNumber() {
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
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setGender(char gender) {
        this.gender = gender;
    }

    public void setUsername(String username) {
        this.username = username;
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
    
    // Hashes a given string into a 128-bit long Argon2id hash with the salt
    // built in using the password4j library
    private static String hashPassword(String given) {
        // Sets the configuration for the argon hasher; Memory=16MB,
        // Iterations=40, Parallelism/Threads=1, Output Length=128 bits, using
        // v19 of Argon2id
        Argon2Function argon = Argon2Function.getInstance(16, 40,
                1, 128, Argon2.ID, 19);
        // Generates the hash of the given string with a random 64 bit salt and
        // the previous argon configuration
        Hash hash = Password.hash(given).addRandomSalt(64)
                .with(argon);
        // Returns the 128-bit hashed string
        return hash.getResult();
    }
    
}
