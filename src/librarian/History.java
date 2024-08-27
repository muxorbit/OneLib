package librarian;

import java.util.Scanner;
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
        String dateOfLoan = "" + currHistoryEntry.getCheckOutDate();
        String borrowingMember = "" + currHistoryEntry.getMemberID();
        
        // Formats that data into a readable string
        historyListEntry = bookID + separator + title + separator + author 
                + separator + ISBN + separator + dateOfLoan + separator 
                + borrowingMember + separator;
        
        /* Checks whether the book has been checked back in and outputs the
           returned/due date accordingly */
        if (currHistoryEntry.getCheckInDate() != null) {
            historyListEntry += currHistoryEntry.getCheckInDate() + separator;
        } else {
            /* Due date is 14 days after check out date so adds that to the 
               check out date */
            historyListEntry += currHistoryEntry.getCheckOutDate().plusDays(14)
                    + separator;
        }
            
        /* Converts the history entry's book's status from true/false to In/Out 
           & adds it to the string that will be returned */
        if (currHistoryEntry.getBookStatus()) historyListEntry += "In";
        else historyListEntry += "Out";
        
        return historyListEntry; // Returns said string
    }
    
    /* Checks to make sure the forbidden char isn't in the 
       were found into a string array that can be displayed as a list to the 
       user */
    public static String [] searchHistory(String query) {
        // Checks if the query contains the forbidden char & return if so
        if (query.contains("^")) {
            String returnStr [] = {"No history entries"};
            return returnStr;
        }
        
        /* Loads all the history entries data into a string that to be searched
           separated by the special char '^' so that there is no interference 
           if the normal " - " separator comes up anywhere in the data */
        String allEntries [] = getHistoryList("^");
        
        // Prepares array for the string data to be loaded into
        String foundEntries [] = new String[allEntries.length];
        int numFound = 0;
        
        /* Iterates through all of the history entries and their data and checks
           the data for the query and if it is found it copies the history entry
           and its data to the array of entries found that will be returned*/
        for (String entry : allEntries) {
            // Scanner used to remove the seperators in the entry's data
            Scanner sc = new Scanner(entry).useDelimiter("^");
            
            while (sc.hasNext()) {
                // Gets part of the entry's data
                String data = sc.next().toLowerCase(); 
                
                // Checks if the data contains the query
                if (data.contains(query.toLowerCase())) {
                    foundEntries[numFound] = entry;
                    numFound++;
                }
            }
        }
        
        // Sets up an array of the correct size that will be returned
        String returnArr [] = new String [numFound];
        
        /* If there are no entries it will change the array so that it will 
           display that there are no entries to the user, if there are it will 
           move that over to an array of the proper size, and convert it so that
           it displays in the correct format to the user */
        if (returnArr.length == 0) {
            returnArr = new String [1];
            returnArr[0] = "No history entries";
        } else {
            System.arraycopy(foundEntries, 0, returnArr, 0
                    , numFound); // Moves to properly sized array
            
            // Corrects the format; \\ as ^ is a special symbol
            returnArr = convertSeparators("\\^", " - "
                    , returnArr);
        }
        
        return returnArr; // Returns the list of books found
    }
    
    /* Converts the given array of strings separated by the given oldSeparator 
       to a new array of strings that are separated by the given newSeparator */
    private static String [] convertSeparators(String oldSeparator
            , String newSeparator, String [] list) {
        // Prepares the string array that will use the new separator
        String convertedList [] = new String [list.length];
        
        // Initialises the string array
        for (int i = 0; i < convertedList.length; i++) {
            convertedList[i] = "";
        }
        
        /* Iterates through each item in the string array with the old separator
           , converts it to use the new separator and saves it in the new 
           separator array */
        for (int i = 0; i < list.length; i++) {
            // Prepares a scanner to break up the string with the old separator
            Scanner sc = new Scanner(list[i]).useDelimiter(oldSeparator);
            
            /* Joins the broken up strings with the new separator and moves it
               to the new separator array */
            while (sc.hasNext()) {
                convertedList[i] += sc.next() + newSeparator;
            }
            
            // Removes the extra separator at the end
            int entryLength = convertedList[i].length() - newSeparator.length();
            convertedList[i] = convertedList[i].substring(0
                    , entryLength);
        }
        
        return convertedList; // Returns the array using the new separator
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
