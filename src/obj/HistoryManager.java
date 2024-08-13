package obj;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Djkcool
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
        String DB[][] = main.DatabaseManager.select("tblHistory", empty,
                0, false, empty, "", empty,
                "");
        // Prepares variables to store data from database
        historyArr = new HistoryEntry [DB.length];
        numberEntries = 0;
        
        /* Stores data from database, row by row, into a HistoryEntry for each
           row using the data from the columns in that row */
        for (int i = 0; i < DB.length; i++) {
            // Stores the common data from the database into easy-to-access vars
            int historyID = Integer.parseInt(DB[i][0]);
            int bookID = Integer.parseInt(DB[i][1]);
            int memberID = Integer.parseInt(DB[i][5]);
            boolean bookStatus = Boolean.parseBoolean(DB[i][2]);
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd "
                    + "HH:mm:ss.SSSSSS");
            LocalDateTime checkOutDate = LocalDateTime.parse(DB[i][3]
                    , dtf);
            
            /* Checks if the book was checked back in (if was checkInDate 
               wouldn't be null, and if so creates a HistoryEntry with that
               data, if not, it won't pass the null to the HistoryEntry */
            if (DB[i][4] != null) {
                LocalDateTime checkInDate = 
                        LocalDateTime.parse(DB[i][4], dtf);
            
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
        // Checks if the pos is a valid pos and if not returns null
        if (pos < numberEntries) {
            return historyArr[pos];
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
    }

    @Override
    public String toString() {
        return "HistoryManager:\nhistoryArr = " + historyArr 
                + "\nnumberEntries = " + numberEntries;
    }
    
    // Adds a new entry that hasn't been checked back in
    public void addEntry(int hID, int bID, boolean bStatus, LocalDateTime cOD
            , int mID) {
        historyArr[numberEntries] = new HistoryEntry(hID, bID, bStatus, cOD
                , mID);
        numberEntries++;
    }
    
    // Adds a new entry that has been checked back in
    public void addEntry(int hID, int bID, boolean bStatus, LocalDateTime cOD
            , LocalDateTime cID, int mID) {
        historyArr[numberEntries] = new HistoryEntry(hID, bID, bStatus, cOD, cID
                , mID);
        numberEntries++;
    }
    
    public void removeEntry(int pos) {
        // Checks if the position given is valid, if not returns from the method
        if (pos >= numberEntries) {
            return;
        }
        
        numberEntries--;
        HistoryEntry historyArrTemp[] = new HistoryEntry[numberEntries];
        for (int i = 0; i < historyArr.length; i++) {
            if (i < pos) historyArrTemp[i] = historyArr[i];
            if (i > pos) historyArrTemp[i - 1] = historyArr[i];
        }
        
        historyArr = historyArrTemp;
    }
}
