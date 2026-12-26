package member.backEnd;

import java.time.LocalDateTime;
import javax.swing.JTextField;
import static main.Utilities.historyManager;
import static main.Utilities.userManager;
import static main.Utilities.CHECKED_IN;
import static main.Utilities.CHECKED_OUT;
import static main.Utilities.bookManager;
import static main.Utilities.requestManager;
import obj.Book;
import static obj.BookManager.ISBNChecker;
import static obj.BookManager.buildBookTableEntry;

/**
 *
 * @author muxorbit
 * OneLib
 * Back-end of ManageBooksUI (Member package)
 */

public class ManageBooks {
    /* Gets all the Books and their data in string arrays and puts those arrays
       in a 2D string array so that it can be used to display a table of all the
       books to the user */
    public static String [][] updateBookTable(String username) {
        // Prepares an array of the required length to be returned 
        String bookTable [][] = new String[bookManager.getNumberBooks()][7];
        
        /* Iterates through all the books in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookTable.length; i++) {
            Book currBook = bookManager.getBook(i);
            bookTable[i] = buildBookTableEntry(currBook
                    , userManager.findMemberUsernameID(username));
        }
        
        return bookTable; // Returns the array of book data
    }
    
    /* Searches for the given query, formats the books that were found into a
        2D string array that can be displayed as a table to the user */
    public static String [][] searchBooks(String query, String username) {
        // Gets the memberID of the given username
        int memberID = userManager.findMemberUsernameID(username);
        
        // Searches for query and loads into array
        Book booksFound [] = bookManager.searchBook(query, memberID);
        
        // Prepares array for the data as string arrays to be loaded into
        String bookList [][] = new String[booksFound.length][7];
        
        /* Iterates through all the books that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookList.length; i++) {
            Book currBook = booksFound[i];
            bookList[i] = buildBookTableEntry(currBook, memberID);
        }
        
        return bookList; // Returns the list of books found
    }
    
    // Gets whether the given bookID is loaned by the given username
    public static boolean bookLoanedByUser(int bookID, String username) {
        // Converts username to memberID
        int memberID = userManager.findMemberUsernameID(username);
        
        /* Gets the pos of the history entry that is checked out and has the 
           same bookID (should always only be 1 at any point in time so should
           be no getting the pos of another history entry with the same ID) */
        int pos = historyManager.findOutBookIDPos(bookID);
        
        /* Checks if a entry was found, if so gets whether it was checked out by
           the given user, if not returns that the book isn't loaned by the user
           as it wasn't found */
        if (pos != -1) {
            return historyManager.getEntry(pos).getMemberID() == memberID;
        } else {
            return false;
        }
    }
    
    // Checks in the book with the given bookID
    public static void checkInBook(int bookID) {
        // Gets the position of the history entry with the given bookID
        int pos = historyManager.findOutBookIDPos(bookID);
        
        /* Checks to make sure that there is a history entry with the given ID
           and that that history entry is checked out */
        if (pos == -1 && historyManager.getEntry(pos).getBookStatus()) return;
        
        // Checks in the entry in the managers/arrays/databases
        historyManager.checkInEntry(pos);
        bookManager.changeBookStatus(bookID, CHECKED_IN);
    }
    
    // Checks out the book with the given bookID
    public static String checkOutBook(int bookID, String username) {
        // Gets the memberID of the current user
        int memberID = userManager.findMemberUsernameID(username);
        
        /* Checks whether the member can check out more books, if not returns
           that the limit has been reached */
        if(!historyManager.memberAllowedToCheckOut(memberID)) {
            return "Limit reached";
        }
        
        // Adds a new entry to the library's history
        historyManager.addEntry(historyManager.findAvailableHistoryID()
                , bookID, CHECKED_OUT, LocalDateTime.now()
                , memberID);
        
        // Updates the books status to checked out in the book database
        bookManager.changeBookStatus(bookID, CHECKED_OUT);
        
        // Returns that the operation was done successfully
        return "Successful";
    }
    
    // Requests the given ISBN
    public static String requestBook(JTextField ISBNField) {
        // Converts the field to a string
        String ISBN = ISBNField.getText();
        
        // Makes sure it is a valid ISBN
        if (!ISBNChecker(ISBN)) return "Invalid; ISBN";
        
        /* Runs the method to add a request to the database (using first
           available requestID, given ISBN, and then it will add 1 request) then
           returns what the method returns */
        return requestManager.addRequest(
                requestManager.findAvailableRequestID(), ISBN, 1);
    }
}
