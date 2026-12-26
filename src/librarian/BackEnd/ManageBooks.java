package librarian.backEnd;

import javax.swing.JCheckBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import static main.Utilities.*;
import obj.Book;
import static obj.BookManager.buildBookTableEntry;

/**
 *
 * @author muxorbit
 * OneLib
 */

public class ManageBooks {
    
    /* Adds a book with the given information to the database of Books after 
       running some conversions and checks on the given data */
    public static String addBook(JTextField titleField, JTextField authorField
            , JTextField ISBNField, Object genreObj) {
        // Converts fields into strings so they can be validated
        String title = titleField.getText();
        String author = authorField.getText();
        String ISBN = ISBNField.getText();
        if (genreObj == null) return "Invalid; Genre";
        String genre = genreObj.toString();
        
        /* Finds the first available book id and stores it to create the new 
           book with it */
        int id = bookManager.findAvailableBookID();
        
        // Removes any formatting the user may have inputted it in with
        ISBN = ISBN.replaceAll("\\W", ""); // Dels all non let/num
        ISBN = ISBN.replaceAll("\\s", ""); // Dels spaces
        
        // Adds the book to the database and returns the messages it returns
        return bookManager.addBook(id, ISBN, title, author, true
                , 0, genre);
    }
    
    /* Gets all the Books and their data in string arrays and puts those arrays
       in a 2D string array so that it can be used to display a table of all the
       books to the user */
    public static String [][] updateBookTable() {
        // Prepares an array of the required length to be returned 
        String bookTable [][] = new String[bookManager.getNumberBooks()][7];
        
        /* Iterates through all the books in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookTable.length; i++) {
            Book currBook = bookManager.getBook(i);
            bookTable[i] = buildBookTableEntry(currBook, -1);
        }
        
        return bookTable; // Returns the array of book data
    }
    
    /* Updates the given Book with the given information, returns any errors or 
       if it was successful */
    public static String updateBook(JTextField titleField
            , JTextField authorField, JTextField ISBNField
            , JSpinner checkOutTimesField, JCheckBox statusBox, Object genreObj
            , int ID, Book book) {
        // Converts fields into strings
        String title = titleField.getText();
        String author = authorField.getText();
        String ISBN = ISBNField.getText();
        if (genreObj == null) return "Invalid; Genre";
        String genre = genreObj.toString();
        
        /* Makes sure checkOutTimes is an int and if so converts it to one, if 
           not cancels the update */
        Object checkOutTimesObj = checkOutTimesField.getValue();
        if (checkOutTimesObj == null) return "Invalid; No. of check out times";
        String cOTStr = checkOutTimesObj.toString();
        
        /* Makes sure that checkOutTimes is an int, if so converts, if not 
           it will returns (cancels the update) */
        if (!isWholeNumber(cOTStr)) {
            return "Invalid; No. of check out times";
        }
        int checkOutTimes = Integer.parseInt(cOTStr);
        
        // Makes sure the status isn't null
        if (statusBox == null) return "Invalid; Checked in status";
        boolean status = statusBox.isSelected();
        
        // Removes any formatting the user may have inputted it in with
        ISBN = ISBN.replaceAll("\\W", ""); // Dels all non let/num
        ISBN = ISBN.replaceAll("\\s", ""); // Dels spaces
        
        // Updates the book in the database and returns the messages it returns
        return bookManager.updateBook(ID, ISBN, title, author
                , status, checkOutTimes, genre);
    }
    
    /* Runs some checks and if passed deletes the Book with the given ID returns
       any errors or if it was successful */
    public static String deleteBook(int IDSelected) {
        // Makes sure it is a valid ID, if not returns
        if (IDSelected < 0) return "Invalid; The selection in the table";
        
        // Deletes the book after finding its position in the database
        bookManager.removeBook(bookManager.findBookIDPos(IDSelected));
        
        return "Successful"; // Returns that the book was deleted successfully
    }
    
    /* Searches for the given query in all of the Books, formats the Books that 
       were found into a string array that can be displayed as a list to the 
       user */
    public static String [][] searchBooks(String query) {
        // Searches for query and loads into array
        Book booksFound [] = bookManager.searchBook(query, -1);
        
        // Prepares array for the string data to be loaded into
        String bookTable [][] = new String[booksFound.length][7];
        
        /* Iterates through all the books that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookTable.length; i++) {
            Book currBook = booksFound[i];
            bookTable[i] = buildBookTableEntry(currBook, -1);
        }
        
        return bookTable; // Returns the list of books found
    }
}
