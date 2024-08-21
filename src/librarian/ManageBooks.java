package librarian;

import javax.swing.JTextField;
import static main.Utilities.*;
import obj.BookManager;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class ManageBooks {
    private static BookManager bm = new BookManager();
    
    /* Adds a book with the given information to the database of books after 
       running some conversions and checks on the given data */
    public static String addBook(JTextField titleField, JTextField authorField
            , JTextField ISBNField, Object genreObj) {
        // Converts fields into strings so they can be validated
        String title = titleField.getText();
        String author = authorField.getText();
        String ISBN = ISBNField.getText();
        String genre = genreObj.toString();
        
        // Makes sure that the title and author aren't too long to be stored
        if (!lengthChecker(title, 250, 1) 
                || !lengthChecker(author, 250, 1)) return "Length";
        
        // Makes sure the title and author don't violate any rules
        if (!violationChecker(title) || !violationChecker(author)) {
            return "Violation";
        }
        
        /* Checks the ISBN and genre with their own specific checkers for 
           violations and whether they are in the correct format (ISBN) or areL
           approved (genre) */
        if (!obj.BookManager.ISBNChecker(ISBN)) return "ISBN";
        if (!obj.BookManager.genreChecker(genre)) return "Genre";
        
        /* Finds the first available book id and stores it to create the new 
           book with it */
        int id = bm.findAvailableBookID();
        // Removes any - in the ISBN before saving (for easier operations)
        ISBN = ISBN.replace("-", ""); 
        
        // Adds the book to the database
        bm.addBook(id, ISBN, title, author, true, 0, genre);
        return "Successful"; // Returns that the operation was successful
    }
    
}
