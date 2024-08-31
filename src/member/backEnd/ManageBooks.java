package member.backEnd;

import java.time.LocalDateTime;
import java.util.Scanner;
import javax.swing.JTextField;
import static main.Utilities.bookManager;
import static main.Utilities.historyManager;
import static main.Utilities.userManager;
import static main.Utilities.CHECKED_IN;
import static main.Utilities.CHECKED_OUT;
import static main.Utilities.requestManager;
import obj.Book;
import static obj.BookManager.ISBNChecker;
import static obj.BookManager.buildBookListEntry;

/**
 *
 * @author Damian Kluza
 * OneLib
 * Back-end of ManageBooksUI (Member package)
 */

public class ManageBooks {
    /* Gets all the books and their data and puts it in a string array so that
       it can be used to display a list of all the books to the user */
    public static String [] updateBookList(String username) {
        String bookList [] = new String[bookManager.getNumberBooks()];
        
        /* Iterates through all the books in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookList.length; i++) {
            Book currBook = bookManager.getBook(i);
            bookList[i] = buildBookListEntry(currBook
                    , userManager.findMemberUsernameID(username));
        }
        
        /* If there are no books it will change the array so that it will 
           display that there are no books to the user */
        if (bookList.length == 0) {
            bookList = new String [1];
            bookList[0] = "No books";
        }
        
        return bookList; // Returns the list of books
    }
    
    /* Finds the ID in the given string and returns it so that it can be used to
       do operations on the book */
    public static int getSelectedID(String selected) {
        // Makes sure the string isn't empty
        if (selected == null) return -1;
        if (selected.isBlank()) return -1;
        
        // Scans the selected given string
        Scanner sc = new Scanner(selected).useDelimiter(" - ");
        
        /* Checks that there is the correct information infront of the ID and 
           if there is it discards it, if there isn't it returns that the ID 
           wasn't found as the given string is in the incorrect format */
        for (int i = 0; i < 2; i++) {
            if (sc.hasNext()) {
                sc.next();
            } else return -1;
        }
        
        // Declares the ID var outside of the if so that it can be used later
        int ID = -1; 
        
        /* Checks if the ID is there and is a valid number, if it is it will get
           the ID from the string, if not it will return that the ID wasn't 
           found */
        if (sc.hasNextInt()) ID = sc.nextInt(); 
        
        sc.close(); // Closes the scanner as it is no longer needed
        return ID; // Returns said ID
    }
    
     /* Searches for the given query, formats the books that were found into a
        string array that can be displayed as a list to the user */
    public static String [] searchBooks(String query, String username) {
        // Gets the memberID of the given username
        int memberID = userManager.findMemberUsernameID(username);
        
        // Searches for query and loads into array
        Book booksFound [] = bookManager.searchBook(query, memberID);
        
        // Prepares array for the string data to be loaded into
        String bookList [] = new String[booksFound.length];
        
        /* Iterates through all the books that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookList.length; i++) {
            Book currBook = booksFound[i];
            bookList[i] = buildBookListEntry(currBook, memberID);
        }
        
        /* If there are no books it will change the array so that it will 
           display to the user that there are no books */
        if (bookList.length == 0) {
            bookList = new String [1];
            bookList[0] = "No books";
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
        historyManager.addEntry(historyManager.findAvailablehistoryID()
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
        if (!ISBNChecker(ISBN)) return "ISBN";
        
        /* Runs the method to add a request to the database (using first
           available requestID, given ISBN, and then it will add 1 request) then
           returns what the method returns */
        return requestManager.addRequest(
                requestManager.findAvailableRequestID(), ISBN, 1);
    }
}
