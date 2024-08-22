package librarian;

import java.util.Scanner;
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
        
        // Makes sure that the title and author aren't too long to be stored
        if (!lengthChecker(title, 250, 1) 
                || !lengthChecker(author, 250, 1)) return "Length";
        
        // Makes sure the title and author don't violate any rules
        if (!violationChecker(title) || !violationChecker(author)) {
            return "Violation";
        }
        
        /* Checks the ISBN and genre with their own specific checkers for 
           violations and whether they are in the correct format (ISBN) or are
           approved (genre) */
        if (!obj.BookManager.ISBNChecker(ISBN)) return "ISBN";
        if (!obj.BookManager.genreChecker(genre)) return "Genre";
        
        /* Finds the first available book id and stores it to create the new 
           book with it */
        int id = bookManager.findAvailableBookID();
        // Removes any - in the ISBN before saving (for easier operations)
        ISBN = ISBN.replace("-", ""); 
        
        // Adds the book to the database
        bookManager.addBook(id, ISBN, title, author, true, 0, genre);
        return "Successful"; // Returns that the operation was successful
    }
    
    /* Gets all the books and their data and puts it in a string array so that
       it can be used to display a list of all the books to the user*/
    public static String [] updateBookList() {
        String bookList [] = new String[bookManager.getNumberBooks()];
        
        /* Iterates through all the books in the database and gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < bookList.length; i++) {
            Book currBook = bookManager.getBook(i);
            String title = currBook.getTitle();
            String author = currBook.getAuthor();
            String bookID = "" + currBook.getBookID();
            String ISBN = currBook.getISBN();
            String genre = currBook.getGenre();
            
            bookList[i] = title + " - " + author + " - " + bookID + " - " + ISBN
                    + " - " + genre + " - ";
            
            // Converts the books status from true/false to In/Out
            if (currBook.getStatus()) bookList[i] += "In";
            else bookList[i] += "Out";
        }
        
        /* If there are no books it will change the array so that it will 
           display that there are no books to the user */
        if (bookList.length == 0) {
            bookList = new String [1];
            bookList[0] = "No books";
        }
        
        return bookList; // Returns the list of book
    }
    
    /* Finds the ID in the given string and returns it so that it can be used to
       do operations on the book */
    public static int getSelectedID(String selected) {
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
    
}
