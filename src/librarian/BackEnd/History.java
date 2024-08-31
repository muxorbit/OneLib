package librarian.backEnd;

import static main.Utilities.bookManager;
import static main.Utilities.historyManager;
import static main.Utilities.outputFormatter;
import static main.Utilities.userManager;
import static main.Utilities.searchList;
import obj.Book;
import obj.HistoryEntry;

/**
 *
 * @author Djkcool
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
    
    /* Updates the list of history entries so that it can be displayed to the 
       user */
    public static String [] updateHistoryList() {
        // Prepares the string where all the entries will be stored
        String historyList [] = getHistoryList(" - ");
        
        /* If there are no history entries it will change the array so that it
           will display that there are no history entries to the user */
        if (historyList.length == 0) {
            historyList = new String [1];
            historyList[0] = "No history entries";
        }
        
        return historyList;
    }
    
    /* Gets the data from the given book and formats it into a readable string
       that can be returned to the user later on */
    public static String buildHistoryListEntry(HistoryEntry currHistoryEntry
            , String separator) {
        // Prepares string that data will be returned in
        String historyListEntry;
        
        // Finds which book the history entry refers to
        int bookIDInt = currHistoryEntry.getBookID();
        
        // Gets the book that the history etnry refers to and stores it
        Book bookOfEntry = bookManager.getBook(bookManager.findBookIDPos(
                bookIDInt));
        
        // Gets the data from the book of the entry and stores it
        String bookID = "" + bookIDInt;
        String title = bookOfEntry.getTitle();
        String author = bookOfEntry.getAuthor();
        String ISBN = bookOfEntry.getISBN();
        
        // Gets the data from the history entry and stores it
        String dateOfLoan = currHistoryEntry.getCheckOutDate()
                .format(outputFormatter);
        String borrowingMember = "" + currHistoryEntry.getMemberID();
        
        // Formats that data into a readable string
        historyListEntry = bookID + separator + title + separator + author 
                + separator + ISBN + separator + dateOfLoan + separator 
                + borrowingMember + separator;
        
        /* Checks whether the book has been checked back in and outputs the
           returned/due date accordingly */
        if (currHistoryEntry.getCheckInDate() != null) {
            historyListEntry += currHistoryEntry.getCheckInDate()
                    .format(outputFormatter) + separator;
        } else {
            /* Due date is 14 days after check out date so adds that to the 
               check out date */
            historyListEntry += currHistoryEntry.getCheckOutDate()
                    .plusDays(14).format(outputFormatter)
                    + separator;
        }
            
        /* Converts the history entry's book's status from true/false to In/Out 
           & adds it to the string that will be returned */
        if (currHistoryEntry.getBookStatus()) historyListEntry += "In";
        else historyListEntry += "Out";
        
        return historyListEntry; // Returns said string
    }
    
    /* Gets the history but with '^' as separators instead of " - " and then 
       searches that history for the given query using the global searchList to
       get a string array with the entries that matched the query and that can
       be displayed as a list to the user */
    public static String [] searchHistory(String query) {
        /* Loads all the history entries data into a string that to be searched
           separated by the special char '^' so that there is no interference 
           if the normal " - " separator comes up anywhere in the data */
        String allEntries [] = getHistoryList("^");
        
        return searchList(query, allEntries, "No History Entries");
    }
    
    /* Gets the list of history entries with their data separated by the given 
       separator */
    private static String [] getHistoryList(String separator) {
        /* Prepares the string where all the entries will be stored that will be
           returned */
        String historyList [] = new String[historyManager.getNumberEntries()];
        
        /* Iterates through all the historys in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < historyList.length; i++) {
            HistoryEntry currHistoryEntry = historyManager.getEntry(i);
            historyList[i] = buildHistoryListEntry(currHistoryEntry
                    , separator);
        }
        
        return historyList; // Returns the string with all the entries
    }
}
