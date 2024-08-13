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
    
    
}
