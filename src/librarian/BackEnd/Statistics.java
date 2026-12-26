package librarian.backEnd;

import static main.Utilities.*;
import obj.Book;
import static obj.BookManager.buildBookTableEntry;


/**
 *
 * @author muxorbit
 * OneLib
 * Back end of StatisticsUI
 */

public class Statistics {
    /* Gets the data for the top 3 book list and from the given string and 
       converts it to a 2D string array that can be used to display the table */
    public static String [][] getBookTableData(String arrStr) {
        // Converts the string to a usuable array
        String IDStr [] = stringToArray(arrStr); 
        
        // Prepares an array for the top 3 list of books that will be returned
        String returnStr [][] = new String[IDStr.length][7];
        
        /* Iterates through each of the top books and gets their data and saves
           it to the array */
        for (int i = 0; i < IDStr.length; i++) {
            Book currBook = bookManager.getBook(bookManager.findBookIDPos(
                    Integer.parseInt(IDStr[i]))); // Gets the book
            // Stores the book's data as a string array in the array
            returnStr[i] = buildBookTableEntry(currBook, -1);
        }
        
        // Returns the array so that it can be shown to the user
        return returnStr;
    }
    
    /* Resets the data that is used to calculate the statistics to reset the s
       statistics */
    public static void resetStatisticsData() {
        historyManager.resetHistory(); // Resets the library's history
        userManager.resetHistoryAll(); // Resets every member's history
        bookManager.resetCount(); // Resets each books num of times checked out
    }
}
