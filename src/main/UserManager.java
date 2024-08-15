package main;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Scanner;
import member.*;
import librarian.*;

/**
 *
 * @author Djkcool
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
        String DB[][] = main.DatabaseManager.select("tblMembers"
                , empty, 0, false, empty, ""
                , empty, "");
        // Prepares variables to store data from database
        memberArr = new Member[DB.length];
        numberMembers = 0;
        
        // Saves the data from each row into a new Member in memberArr
        for (int i = 0; i < DB.length; i++) {
            int memberID = Integer.parseInt(DB[i][0]);
            String fN = DB[i][1];
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd "
                    + "HH:mm:ss.SSSSSS");
            LocalDateTime dob = LocalDateTime.parse(DB[i][2]
                    , dtf);
            char g = DB[i][3].charAt(0);
            String IDN = DB[i][4];
            String memberUsername = DB[i][5];
            String memberPassword = DB[i][6];
            String hBID[] = stringToArray(DB[i][7]);
            String statsArr[] = stringToArray(DB[i][8]);            
            
            
            memberArr[i] = new Member(memberID, IDN, fN, memberUsername
                     , memberPassword, dob, g, hBID, statsArr);
            
            numberMembers++; 
        }
        
        
        // Librarians
        // Loads Librarians from database
        String LDB[][] = main.DatabaseManager.select("tblLibrarians"
                , empty, 0, false, empty, ""
                , empty, "");
        librarianArr = new Librarian[LDB.length];
        numberLibrarians = 0;
        
        // Saves the data from each row into a new Librarian in librarianArr
        for (int i = 0; i < LDB.length; i++) {
            int librarianID = Integer.parseInt(LDB[i][0]);
            String librarianUsername = LDB[i][1];
            String librarianPassword = LDB[i][2];
            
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
        if (pos < numberMembers) {
            return memberArr[pos];
        } else return null;
    }

    public Librarian[] getLibrarianArr() {
        return librarianArr;
    }
    
    public Librarian getLibrarian(int pos) {
        if (pos < numberLibrarians) {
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
    }

    public void setLibrarianArr(Librarian[] lArr) {
        this.librarianArr = lArr;
    }

    @Override
    public String toString() {
        return "UserManager:\nmemberArr = " + Arrays.toString(memberArr) 
                + "\nlibrarianArr = " + Arrays.toString(librarianArr) 
                + "\nnumberMembers = " + numberMembers + "\nnumberLibrarians = "
                + numberLibrarians;
    }
    
    // Adds a new member with the required information
    public void addMember(int mID, String fN, LocalDateTime dob, char g, String IDN
            , String uname, String pword, String hBID[]) {
        if (checkUsername(uname)) return;
        if (findMemberIDPos(mID) != -1) return;
        
        // Creates temp bigger array (so can add another entry to the array)
        Member temp [] = new Member[numberMembers + 1];
        // Moves the exisitng members to the new array
        for (int i = 0; i < numberMembers; i++) {
            temp[i] = memberArr[i];
        }
        
        String empty [] = new String [0];
        
        // Adds the new entry
        temp[numberMembers] = new Member(mID, IDN, fN, uname, pword, dob, g
                , hBID, empty);
        numberMembers++; // Update to include new member
        
        memberArr = temp; // Saves temporary array into the normal array
    }
    
    // Adds a new librarian with the required information
    public void addLibrarian(int lID, String uname, String pword) {
        if (checkUsername(uname)) return;
        if (findLibrarianIDPos(lID) != -1) return;
        
        // Creates temp bigger array (so can add another entry to the array)
        Librarian temp [] = new Librarian[numberLibrarians + 1];
        // Moves the exisitng librarians to the new array
        for (int i = 0; i < numberLibrarians; i++) {
            temp[i] = librarianArr[i];
        }
        
        // Adds the new entry
        temp[numberLibrarians] = new Librarian(lID, uname, pword);
        numberLibrarians++; // Update to include new librarian
        
        librarianArr = temp; // Saves temporary array into the normal array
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
    
    // Checks whether the given username has been used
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
    
    // Finds the position of the given memberID; -1 means it wan't found
    private int findMemberIDPos(int ID) {
        for (int i = 0; i < numberMembers; i++) {
            int data = memberArr[i].getMemberID();
            if (data == ID) {
                return i;
            }
        }
        return -1;
    }
    
    // Find the pos of the given librarianID
    private int findLibrarianIDPos(int ID) {
        for (int i = 0; i < numberLibrarians; i++) {
            int data = librarianArr[i].getLibrarianID();
            if (data == ID) {
                return i;
            }
        }
        return -1;
    }
    
    // Converts a given string to a string array
    private String[] stringToArray(String arrStr) {
        arrStr = arrStr.substring(1);
        int numberElements = 0;
        String tempArr [] = new String[10000000];
        Scanner sc = new Scanner(arrStr).useDelimiter(",");
        
        while (sc.hasNext()) {
            tempArr[numberElements] = sc.next();
            numberElements++;
        }
        
        String returnArr[] = new String[numberElements];
        for (int i = 0; i < numberElements; i++) {
            returnArr[i] = tempArr[i];
        }
        
        return returnArr;
    }
}
