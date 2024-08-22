package librarian;

import java.util.Scanner;
import javax.swing.JCheckBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import static main.Utilities.*;
import obj.Book;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class ManageBooks {
    
    /* Adds a book with the given information to the database of books after 
       running some conversions and checks on the given data */
    public static String addBook(JTextField titleField, JTextField authorField
            , JTextField ISBNField, Object genreObj) {
        // Converts fields into strings so they can be validated
        String title = titleField.getText();
        String author = authorField.getText();
        String ISBN = ISBNField.getText();
        if (genreObj == null) return "Genre";
        String genre = genreObj.toString();
        
        /* Finds the first available book id and stores it to create the new 
           book with it */
        int id = bookManager.findAvailableBookID();
        // Removes any - in the ISBN before saving (for easier operations)
        ISBN = ISBN.replace("-", ""); 
        
        // Adds the book to the database and returns the messages it returns
        return bookManager.addBook(id, ISBN, title, author, true
                , 0, genre);
    }
    
    /* Gets all the books and their data and puts it in a string array so that
       it can be used to display a list of all the books to the user*/
    public static String [] updateBookList() {
        String bookList [] = new String[bookManager.getNumberBooks()];
        
        /* Iterates through all the books in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookList.length; i++) {
            Book currBook = bookManager.getBook(i);
            bookList[i] = buildBookListEntry(currBook);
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
    
    // Updates the given book with the given information
    public static String updateBook(JTextField titleField
            , JTextField authorField, JTextField ISBNField
            , JSpinner checkOutTimesField, JCheckBox statusBox, Object genreObj
            , int ID, Book book) {
        // Converts fields into strings
        String title = titleField.getText();
        String author = authorField.getText();
        String ISBN = ISBNField.getText();
        if (genreObj == null) return "Genre";
        String genre = genreObj.toString();
        
        /* Makes sure checkOutTimes is an int and if so converts it to one, if 
           not cancels the update */
        Object checkOutTimesObj = checkOutTimesField.getValue();
        if (checkOutTimesObj == null) return "CheckOutTimes";
        String cOTStr = checkOutTimesObj.toString();
        
        /* Makes sure that checkOutTimes is an int, if so converts, if not 
           it will returns (cancels the update) */
        if (!isWholeNumber(cOTStr)) return "CheckOutTimes";
        int checkOutTimes = Integer.parseInt(cOTStr);
        
        // Makes sure the status isn't null
        if (statusBox == null) return "Status";
        boolean status = statusBox.isSelected();
        
        // Removes any - in the ISBN before saving (for easier operations)
        ISBN = ISBN.replace("-", ""); 
        
        // Updates the book in the database and returns the messages it returns
        return bookManager.updateBook(ID, ISBN, title, author
                , status, checkOutTimes, genre);
    }
    
    // Runs some checks and if passed deletes the book with the given ID
    public static String deleteBook(int IDSelected) {
        // Makes sure it is a valid ID, if not returns
        if (IDSelected < 0) return "Invalid Selection";
        
        // Deletes the book after finding its position in the database
        bookManager.removeBook(bookManager.findBookIDPos(IDSelected));
        
        return "Successful"; // Returns that the book was deleted successfully
    }
    
    /* Runs the checks on the given string (query); separate as the other method
       will be used to directly update the list so can't be used to send msgs */
    public static String checkQuery(String query) {
        // Checks if the string is within length bounds, returns if so
        if (!lengthChecker(query, 250, 0)) return "Length";
        
        // Checks whether the string violates any rules, returns if so
        if (!violationChecker(query)) return "Violation";
        
        return "Valid"; // Returns that it is valid if got this far
    }
    
    /* Searches for the given query, formats the books that 
       were found into a string array that can be displayed as a list to the 
       user */
    public static String [] searchBooks(String query) {
        // Searches for query and loads into array
        Book booksFound [] = bookManager.searchBook(query);
        
        // Prepares array for the string data to be loaded into
        String bookList [] = new String[booksFound.length];
        
        /* Iterates through all the books that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookList.length; i++) {
            Book currBook = booksFound[i];
            bookList[i] = buildBookListEntry(currBook);
        }
        
        /* If there are no books it will change the array so that it will 
           display that there are no books to the user */
        if (bookList.length == 0) {
            bookList = new String [1];
            bookList[0] = "No books";
        }
        
        return bookList; // Returns the list of books found
    }
    
    /* Gets the data from the given book and formats it into a readable string
       that can be returned to the user later on */
    private static String buildBookListEntry(Book currBook) {
        // Prepares string that data will be returned in
        String bookListEntry = "";
        
        // Gets the data from the book and stores it
        String title = currBook.getTitle();
        String author = currBook.getAuthor();
        String bookID = "" + currBook.getBookID();
        String ISBN = currBook.getISBN();
        String genre = currBook.getGenre();
        String checkOutTimes = "" + currBook.getCheckOutTimes();
        
        // Formats that data into a readable string
        bookListEntry = title + " - " + author + " - " + bookID + " - " + ISBN
                + " - " + genre + " - " + checkOutTimes + " - ";
            
        /* Converts the books status from true/false to In/Out & adds it to the
           string that will be returned */
        if (currBook.getStatus()) bookListEntry += "In";
        else bookListEntry += "Out";
        
        return bookListEntry; // Returns said string
    }
    
    
}
