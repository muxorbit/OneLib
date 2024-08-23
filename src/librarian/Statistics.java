package librarian;

import static main.Utilities.bookManager;
import static main.Utilities.stringToArray;
import obj.Book;
import static obj.BookManager.buildBookListEntry;


/**
 *
 * @author Djkcool
 * OneLib
 * Back end of StatisticsUI
 */

public class Statistics {
    /* Gets the data for the top 3 book list and from the given string and 
       converts it to a string array that can be used to display the list */
    public static String [] getBookListData(String arrStr) {
        // Converts the string to a usuable array
        String IDStr [] = stringToArray(arrStr); 
        
        // Prepares an array for the top 3 list of books that will be returned
        String returnStr [] = new String[IDStr.length];
        
        /* Iterates through each of the top books and gets their data and saves
           it to the array */
        for (int i = 0; i < IDStr.length; i++) {
            Book currBook = bookManager.getBook(bookManager.findBookIDPos(
                    Integer.parseInt(IDStr[i]))); // Gets the book
            // Stores the book's data as a string in the array
            returnStr[i] = buildBookListEntry(currBook);
        }
        
        // Returns the array so that it can be shown to the user
        return returnStr;
    }
}
