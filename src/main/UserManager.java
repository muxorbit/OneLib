package main;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
