package obj;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import static main.Utilities.CHECKED_OUT;
import static main.Utilities.FROMACCESSFORMATTER;
import static main.Utilities.OUTPUTFORMATTER;
import static main.Utilities.userManager;

/**
 *
 * @author muxorbit
 * OneLib
 */

public class HistoryManager {
    // Variables
    private HistoryEntry historyArr [];
    private int numberEntries;

    // Constructor loads required data from the database
    public HistoryManager() {
        // Loads history entries from database
        String empty[] = new String[0];
        ArrayList<ArrayList<String>> DB = main.DatabaseManager.select(
                "tblHistory", empty, 0, false, empty
                , "", empty, "");
        // Prepares variables to store data from database
        historyArr = new HistoryEntry [DB.size()];
        numberEntries = 0;
        
        /* Stores data from database, row by row, into a HistoryEntry for each
           row using the data from the columns in that row */
        for (int i = 0; i < DB.size(); i++) {
            // Stores the common data from the database into easy-to-access vars
            int historyID = Integer.parseInt(DB.get(i).get(0));
            int bookID = Integer.parseInt(DB.get(i).get(1));
            int memberID = Integer.parseInt(DB.get(i).get(5));
            boolean bookStatus = Boolean.parseBoolean(
                    DB.get(i).get(2));
            LocalDateTime checkOutDate = LocalDateTime.parse(
                    DB.get(i).get(3)
                    , FROMACCESSFORMATTER);
            
            /* Checks if the book was checked back in (if was checkInDate 
               wouldn't be null, and if so creates a HistoryEntry with that
               data, if not, it won't pass the null to the HistoryEntry */
            if (DB.get(i).get(4) != null) {
                LocalDateTime checkInDate = 
                        LocalDateTime.parse(DB.get(i).get(4)
                                , FROMACCESSFORMATTER);
            
                historyArr[i] = new HistoryEntry(historyID, bookID
                        , bookStatus, checkOutDate, checkInDate
                        , memberID); // Creating HE with checkInDate
            } else {
                // Creating HistoryEntry without checkInDate
                historyArr[i] = new HistoryEntry(historyID, bookID
                        , bookStatus, checkOutDate, memberID);
            }
            
            numberEntries++; // Updates no. entries to include newly added entry
        }
    }

    // Getters
    public HistoryEntry[] getHistoryArr() {
        return historyArr;
    }

    public HistoryEntry getEntry(int pos) {
        /* Checks if the pos is a valid pos, and that there are entries and if
           not returns null */
        if (numberEntries > 0) { 
            if (pos < numberEntries && pos >= 0) return historyArr[pos];
            else return null;
        } else return null;
    }
    
    public int getNumberEntries() {
        return numberEntries;
    }

    // Setters
    public void setHistoryArr(HistoryEntry[] hArr) {
        this.historyArr = hArr;
        // Sets numberEntries to reflect number of entries in new array
        this.numberEntries = hArr.length;
        saveHistory();
    }

    @Override
    public String toString() {
        return "HistoryManager:\nhistoryArr = " + Arrays.toString(historyArr) 
                + "\nnumberEntries = " + numberEntries;
    }
    
    // Adds a new entry that hasn't been checked back in
    public void addEntry(int hID, int bID, boolean bStatus, LocalDateTime cOD
            , int mID) {
        // Creates temp bigger array (so can add another entry to the array)
        HistoryEntry temp [] = new HistoryEntry[numberEntries + 1];
        // Moves the exisitng entries to the new array
        System.arraycopy(historyArr, 0, temp, 0
                , numberEntries);
        
        // Adds the new entry
        temp[numberEntries] = new HistoryEntry(hID, bID, bStatus, cOD
                , mID);
        numberEntries++; // Updates numberEntries to include new entry
        
        historyArr = temp; // Saves temporary array into the normal array
        
        // Adds the history entry to the member's history entry array
        userManager.addHistoryEntryToMember(hID, mID);
        saveHistory(); // Saves the changes
    }
    
    // Adds a new entry that has been checked back in
    public void addEntry(int hID, int bID, boolean bStatus, LocalDateTime cOD
            , LocalDateTime cID, int mID) {
        HistoryEntry temp [] = new HistoryEntry[numberEntries + 1];
        System.arraycopy(historyArr, 0, temp, 0
                , numberEntries);
        
        temp[numberEntries] = new HistoryEntry(hID, bID, bStatus, cOD, cID
                , mID);
        numberEntries++;
        
        historyArr = temp;
        
        // Adds the history entry to the member's history entry array
        userManager.addHistoryEntryToMember(hID, mID);
        saveHistory(); // Saves the changes
    }
    
    /* Removes the entry at the given position by shifting it out and then 
       shrinks the array to match the new number of entries. */
    public void removeEntry(int pos) {
        // Checks if the position given is valid, if not returns from the method
        if (pos >= numberEntries || pos < 0) {
            return;
        }
        
        numberEntries--; // Decreases the number of entries for the new array
        // Creates a temporary array to store a smaller version of the array
        HistoryEntry historyArrTemp[] = new HistoryEntry[numberEntries];
        /* Goes through the array entry by entry, and saves entries below
           the deleted position to their current position and the entries above
           it to the position below their current position */
        for (int i = 0; i < historyArr.length; i++) {
            if (i < pos) historyArrTemp[i] = historyArr[i];
            if (i > pos) historyArrTemp[i - 1] = historyArr[i];
        }
        
        // Saves the temporary array to the new array
        historyArr = historyArrTemp;
        saveHistory();
    }
    
    /* Deletes all of the history entries with the given memberID and saves the
       changes to the database */
    public void removeMemberHistory(int memberID) {
        /* Prepares a temporary array to store all the entries except for the
           ones with the given bookID */
        HistoryEntry[] tempArr = new HistoryEntry [historyArr.length];
        int numEntries = 0;
        
        /* Iterates through each of the entries in the array and if they don't 
           have the given bookID saves them to the temporary array using the 
           numEntries var as position, then incs the count of entries to remain
           accurate */
        for (HistoryEntry historyArr1 : historyArr) {
            if (historyArr1.getMemberID() != memberID) { // Checks if has given ID
                tempArr[numEntries] = historyArr1; // Save to temp array
                numEntries++; // Inc num entries in temp
            }
        }
        
        // Sets the arrays to the new size and overwrites any old data
        historyArr = new HistoryEntry[numEntries];
        numberEntries = numEntries;
        
        /* Checks if there are still any entries left and if so moves the temp 
           array to the main array */
        if (numEntries > 0) System.arraycopy(tempArr, 0, historyArr
                , 0, numEntries);
        saveHistory(); // Saves the changes to the database
    }
    
    /* Deletes all of the history entries with the given bookID and saves the
       changes to the database */
    public void removeBookHistory(int bookID) {
        /* Prepares a temporary array to store all the entries except for the
           ones with the given bookID */
        HistoryEntry[] tempArr = new HistoryEntry [historyArr.length];
        int numEntries = 0;
        
        /* Iterates through each of the entries in the array and if they don't 
           have the given bookID saves them to the temporary array using the 
           numEntries var as position, then incs the count of entries to remain
           accurate */
        for (HistoryEntry historyArr1 : historyArr) {
            if (historyArr1.getBookID() != bookID) { // Checks if has given ID
                tempArr[numEntries] = historyArr1; // Save to temp array
                numEntries++; // Inc num entries in temp
            }
        }
        
        // Sets the arrays to the new size and overwrites any old data
        historyArr = new HistoryEntry[numEntries];
        numberEntries = numEntries;
        
        /* Checks if there are still any entries left and if so moves the temp 
           array to the main array */
        if (numEntries > 0) System.arraycopy(tempArr, 0, historyArr
                , 0, numEntries);
        saveHistory(); // Saves the changes to the database
    }
    
    /* Resets all of the history entries in the array excluding any history 
       entries that are still checked out and saves the changes to the 
       database */
    public void resetHistory() {
        // Preps a temp array to store the history entries that are checked out
        HistoryEntry[] tempArr = new HistoryEntry [historyArr.length];
        int numEntries = 0;
        
        /* Iterates through each of the entries in the array and if they are 
           checked out saves them to the temporary array using the numEntries 
           var as position, then incs the count of entries to remain accurate */
        for (HistoryEntry historyArr1 : historyArr) {
            if (historyArr1.getBookStatus() == CHECKED_OUT) { // Checks if out
                tempArr[numEntries] = historyArr1; // Save to temp array
                numEntries++; // Inc num entries in temp
            }
        }
        
        // Sets the arrays to the new size and overwrites any old data
        historyArr = new HistoryEntry[numEntries];
        numberEntries = numEntries;
        
        /* Checks if there are still any entries left and if so moves the temp 
           array to the main array */
        if (numEntries > 0) System.arraycopy(tempArr, 0, historyArr
                , 0, numEntries);
        saveHistory(); // Saves the changes to the database
    }
    
    /* Returns whether the member has reached the limit on the number of books
       one member can have checked out at one point in time */
    public boolean memberAllowedToCheckOut(int memberID) {
        int numBooksCheckedOut = 0;
        
        /* Searches all in the array for the member's ID and if it checked out
           and if both are true it increments the total number of books the
           member has checked out */
        for (int i = 0; i < numberEntries; i++) {
            int data = historyArr[i].getMemberID(); // Gets entry's memberID
            boolean in = historyArr[i].getBookStatus(); // Gets if book is in
            
            // Checks if id's match and if book is out
            if (data == memberID && !in) {
               numBooksCheckedOut++; // Inc tot. num of book's member has out
            }
        }
        
        /* Returns whether the total number of books the member has checked out
           is below the limit that they can check out (10 books) */
        return numBooksCheckedOut < 10;
    }

    // Checks in the history entry at the given position & saves the changes
    public void checkInEntry(int pos) {
        historyArr[pos].checkInBook(); // Checks in
        saveHistory(); // Saves the changes to the database
    }
    
    // Searchs all the HistoryEntries for the given query
    public HistoryEntry[] searchHistory(String query) {
        // Checks if the query contains the forbidden char & return if so
        if (query.contains("^")) return null;
        
        /* Creates an temp array with the max amount of entries that could
           be found */
        HistoryEntry[] temp = new HistoryEntry[numberEntries];
        int tempNumEntries = 0; // Counts how many entries have been found
        
        // Searches all the entries for the data
        for (int i = 0; i < numberEntries; i++) {
            String data = historyArr[i].toString();
            if (data.contains(query)) {
                temp[tempNumEntries] = historyArr[i];
                tempNumEntries++;
            }
        }
        
        // Creates smaller array with just the number of entries found
        HistoryEntry[] returnArr = new HistoryEntry[tempNumEntries];
        // Moves the found entries over
        System.arraycopy(temp, 0, returnArr, 0
                , tempNumEntries);
        return returnArr;
    }
    
    // Find the first available historyID
    public int findAvailableHistoryID() {
        // No worry of not finding one as there are infinite IDs
        int availableID = 0; // Starts at lowest possible num
        // Checks if the current ID is used, if so checks the next
        while (findHistoryIDPos(availableID) != -1) {
            availableID++;
        }
        // After finds one that not used it returns it
        return availableID;
    }
    
    // Finds the position in the database of the given historyID
    public int findHistoryIDPos(int ID) {
        // Searches all in the array for the history ID & returns pos if found
        for (int i = 0; i < numberEntries; i++) {
            int data = historyArr[i].getHistoryID();
            if (data == ID) {
                return i;
            }
        }
        return -1;
    }
    
    /* Finds the position in the database of the given bookID, if the book is 
       checked out */
    public int findOutBookIDPos(int ID) {
        // Searches all in the array for the book ID & returns pos if found
        for (int i = 0; i < numberEntries; i++) {
            int data = historyArr[i].getBookID();
            boolean in = historyArr[i].getBookStatus(); // Gets if book is in
            
            // Checks if id's match and if book is out
            if (data == ID && !in) {
                return i;
            }
        }
        
        return -1; // Returns -1 if nothing found
    }
    
    /* Saves the historyArr array into the history table in the database by
       Deleting all exisiting data in the array and then inserting the new 
       data */
    private void saveHistory() {
        // Deletes all current entries
        main.DatabaseManager.delete("tblHistory", "");
        
        // Saves each entry in the array, 1 by 1
        for (HistoryEntry historyArr1 : historyArr) {
            // Creates an empty array to show that all columns will be entered
            String columns [] = new String [0];
            // Values to be inserted
            String values [] = new String [6];
            values[0] = "" + historyArr1.getHistoryID();
            values[1] = "" + historyArr1.getBookID();
            values[2] = "" + historyArr1.getBookStatus();
            values[3] = OUTPUTFORMATTER.format(
                    historyArr1.getCheckOutDate());
            LocalDateTime checkInDate = historyArr1.getCheckInDate();
            
            /* Checks if the book has a check in date, if not it resets to the
            default value */
            if (checkInDate == null) {
                values[4] = null;
            } else {
                values[4] = OUTPUTFORMATTER.format(checkInDate);
            }
            
            values[5] = "" + historyArr1.getMemberID();
            
            String valueTypes [] = {"int", "int", "boolean", "Date", "Date"
                    , "int"};
            main.DatabaseManager.insert("tblHistory", columns, values
                    , valueTypes, "");
        }
    }
}
