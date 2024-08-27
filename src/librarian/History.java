package librarian;

import static main.Utilities.bookManager;
import static main.Utilities.historyManager;
import static main.Utilities.userManager;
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
        String historyList [] = new String[historyManager.getNumberEntries()];
        
        /* Iterates through all the historys in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < historyList.length; i++) {
            HistoryEntry currHistoryEntry = historyManager.getEntry(i);
            historyList[i] = buildHistoryListEntry(currHistoryEntry);
        }
        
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
    public static String buildHistoryListEntry(HistoryEntry currHistoryEntry) {
        // Prepares string that data will be returned in
        String bookListEntry;
        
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
        String dateOfLoan = "" + currHistoryEntry.getCheckOutDate();
        String borrowingMember = "" + currHistoryEntry.getMemberID();
        
        // Formats that data into a readable string
        bookListEntry = bookID + " - " + title + " - " + author + " - " + ISBN
                + " - " + dateOfLoan + " - " + borrowingMember + " - ";
        
        /* Checks whether the book has been checked back in and outputs the
           returned/due date accordingly */
        if (currHistoryEntry.getCheckInDate() != null) {
            bookListEntry += currHistoryEntry.getCheckInDate() + " - ";
        } else {
            // Due date is 14 days after check out date so adds that to ----------------
            bookListEntry += currHistoryEntry.getCheckOutDate().plusDays(14)
                    + " - ";
        }
            
        /* Converts the history entry's book's status from true/false to In/Out 
           & adds it to the string that will be returned */
        if (currHistoryEntry.getBookStatus()) bookListEntry += "In";
        else bookListEntry += "Out";
        
        return bookListEntry; // Returns said string
    }
}
