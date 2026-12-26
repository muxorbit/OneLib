package librarian.backEnd;

import static main.Utilities.bookManager;
import static main.Utilities.historyManager;
import static main.Utilities.OUTPUTFORMATTER;
import static main.Utilities.userManager;
import static main.Utilities.searchTable;
import member.Member;
import obj.Book;
import obj.HistoryEntry;

/**
 *
 * @author muxorbit
 * OneLib
 * Back-end of the HistoryUI class
 */

public class History {
    /* Resets the history (deletes all of the history entries at the library) 
       including every user's history and every book's count of times checked 
       out */
    public static void resetHistory() {
        historyManager.resetHistory(); // Resets library's history
        userManager.resetHistoryAll(); // Resets user's history
        bookManager.resetCount(); // Resets book's count of times checked out
    }
    
    /* Updates the table of history entries so that it can be displayed to the 
       user */
    public static String [][] updateHistoryTable() {
        /* Prepares the string where all the entries will be stored that will be
           returned */
        String historyList [] [] = new String[historyManager.getNumberEntries()][8];
        
        /* Iterates through all the entries in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < historyList.length; i++) {
            HistoryEntry currHistoryEntry = historyManager.getEntry(i);
            historyList[i] = buildHistoryTableEntry(currHistoryEntry);
        }
        
        return historyList; // Returns the string with all the entries
    }
    
    /* Gets the data from the given HistoryEntry and formats it into a string of
       the correct format for the history table so that can be shown to the user
    */
    public static String [] buildHistoryTableEntry(
            HistoryEntry currHistoryEntry) {
        // Prepares string array that data will be returned in
        String [] historyTableEntry = new String [8];
        
        // Finds which book the history entry refers to
        int bookIDInt = currHistoryEntry.getBookID();
        
        // Gets the book that the history entry refers to and stores it
        Book bookOfEntry = bookManager.getBook(bookManager.findBookIDPos(
                bookIDInt));
        
        // Makes sure that the book exists
        if (bookOfEntry == null) return historyTableEntry;
        
        // Gets the data from the book of the entry and stores it
        historyTableEntry[0] = bookOfEntry.getTitle();
        historyTableEntry[1] = bookOfEntry.getAuthor();
        historyTableEntry[2] = "" + bookIDInt;
        historyTableEntry[3] = bookOfEntry.getISBN();
        
        // Gets the data from the history entry and stores it
        historyTableEntry[4] = currHistoryEntry.getCheckOutDate()
                .format(OUTPUTFORMATTER);
        
        // Gets the username of the Member that took out the entry and stores it
        int pos = userManager.findMemberIDPos(
                currHistoryEntry.getMemberID());
        Member currMember = userManager.getMember(pos);
        historyTableEntry[5] = currMember.getUsername();
        
        /* Checks whether the book has been checked back in and outputs the
           returned/due date accordingly */
        if (currHistoryEntry.getCheckInDate() != null) {
            historyTableEntry[6] = currHistoryEntry.getCheckInDate()
                    .format(OUTPUTFORMATTER);
        } else {
            /* Due date is 14 days after check out date so adds that to the 
               check out date */
            historyTableEntry[6] = currHistoryEntry.getCheckOutDate()
                    .plusDays(14).format(OUTPUTFORMATTER);
        }
            
        /* Converts the history entry's book's status from true/false to In/Out 
           & adds it to the string array that will be returned */
        if (currHistoryEntry.getBookStatus()) historyTableEntry [7] = "In";
        else historyTableEntry[7] = "Out";
        
        return historyTableEntry; // Returns said string array
    }
   
    /* Gets the history and then it searches it and returns what is found in a 
       2D string array that can be displayed to the user in a table */
    public static String [][] searchHistory(String query) {
        // Gets all of the history entries that'll be searched
        String allEntries [][] = updateHistoryTable();
        
        // Searches them and returns what is found
        return searchTable(query, allEntries);
    }
}
