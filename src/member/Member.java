package member;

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
    private String[] statisticsArr;
    private int[] historyArr;
    

    // Constructor
    public Member(int ID, int IDN, String fN, String uname, String pword,
            LocalDate dob, char g, int hBID[], String[] statsArr) {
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

    public int[] getHistoryArr() {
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
    
    
}
