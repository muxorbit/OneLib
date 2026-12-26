package member.backEnd;

import member.Member;
import static main.Utilities.bookManager;
import static main.Utilities.GENREARR;
import static main.Utilities.historyManager;
import static main.Utilities.isWholeNumber;
import static main.Utilities.OUTPUTFORMATTER;
import static main.Utilities.searchTable;
import static main.Utilities.userManager;
import obj.Book;
import obj.HistoryEntry;

/**
 *
 * @author muxorbit
 * OneLib
 * Back-end of StatsAndHistoryUI
 */

public class StatsAndHistory {
    /* Resets the history of the Member with the given username (Keeps any 
       entries that are checked out at the time of reset) */
    public static void resetHistory(String username) {
        // Gets the position of the Member with the given username
        int pos = userManager.findMemberUnamePos(username);
        
        /* Gets the Member at that position (loaded and saved so change is saved
           to database) */
        Member currMember = userManager.getMember(pos);
        currMember.resetHistory(); // Resets that Member's history
        
        // Saves the change to the manager (saves it to database)
        userManager.setMember(currMember, username);
    }
    
    /* Gets the history array and then searches that array for the given query
       using the global searchTable method to get a 2D string array with the
       entries that matched the query and that can be displayed as a table to
       the user */
    public static String [][] searchHistory(String query
            , String username) {
        /* Loads all the history entries data into a 2D string array that can be
           searched */
        String allEntries [][] = buildHistoryTable(username);
        
        // Runs the global table searcher and returns what it returns
        return searchTable(query, allEntries);
    }
    
    /* Gets the history for the Member with the given username and then returns
       the formatted version of it so that it can be shown to the user */
    public static String [][] buildHistoryTable(String username) {
        // Gets the history of the member with the given username
        String [] history = userManager.getMember(
                userManager.findMemberUnamePos(username))
                .getHistoryArr();
        
        // Creates an array that will store the formatted history
        String [][] formattedHistory = new String[history.length][7];
        
        // Counter variable to be used in the following for loop
        int count = 0;
        
        /* Iterates through each history item and puts the formatted version of
           it in formattedHistory; goes from last to first it the formatted 
           array but first to last in the old array (using the count variable) 
           so that the array is inverted so that it is in the order of most
           recent to oldest */
        for (int i = formattedHistory.length - 1; i >= 0 ; i--) {
            formattedHistory[i] = buildHistoryTableEntry(history[count]);
            count++; // Increments count
        }
        
        return formattedHistory; // Returns the array of the formatted history
    }
    
    /* Gets the statistics for the Member with the given username and then 
       returns the formatted version of them in a 2D array (part, statistic) */
    public static String [][] buildStatisticsList(String username) {
        // Gets the statistics in the raw format
        long [] rawStatistics = userManager.getMember(
                userManager.findMemberUnamePos(username))
                .calcStatistics();
        
        // Creates an array that will contain the formatted statistics
        String [][] statisticsArr = new String [2][25];
        
        // Formats the statistics for the books borrowed by genre list
        statisticsArr[0] = buildBooksBorrowedList(rawStatistics);
        
        // Formats the statistics for the ave length loaned by genre list
        statisticsArr[1] = buildLengthLoanList(rawStatistics);
        
        // Returns the array with the formatted statistics
        return statisticsArr;
    }
    
    /* Gets the data from the given HistoryEntry and formats it into a string 
       array of the correct format for the history table so that can be shown to
       the user */
    public static String [] buildHistoryTableEntry(String historyID) {
        // Makes sure that the ID is a valid number
        if (!isWholeNumber(historyID)) return new String [0];
        
        // Gets the history entry with the given ID
        HistoryEntry currHistoryEntry = historyManager.getEntry(
                historyManager.findHistoryIDPos(
                        Integer.parseInt(historyID)));
        
        // Prepares string array that data will be returned in
        String [] historyTableEntry = new String [7];
        
        // Finds which book the history entry refers to
        int bookIDInt = currHistoryEntry.getBookID();
        
        // Gets the book that the history entry refers to and stores it
        Book bookOfEntry = bookManager.getBook(bookManager.findBookIDPos(
                bookIDInt));
        
        // Makes sure that the book exists
        if (bookOfEntry == null) return historyTableEntry;
        
        // Gets the data from the book of the entry and stores it
        historyTableEntry[0] = bookOfEntry.getTitle();
        historyTableEntry[1] = bookOfEntry.getAuthor();
        historyTableEntry[2] = "" + bookIDInt;
        historyTableEntry[3] = bookOfEntry.getISBN();
        
        // Gets the data from the history entry and stores it
        historyTableEntry[4] = currHistoryEntry.getCheckOutDate()
                .format(OUTPUTFORMATTER);
        
        /* Checks whether the book has been checked back in and outputs the
           returned/due date accordingly */
        if (currHistoryEntry.getCheckInDate() != null) {
            historyTableEntry[5] = currHistoryEntry.getCheckInDate()
                    .format(OUTPUTFORMATTER);
        } else {
            /* Due date is 14 days after check out date so adds that to the 
               check out date */
            historyTableEntry[5] = currHistoryEntry.getCheckOutDate()
                    .plusDays(14).format(OUTPUTFORMATTER);
        }
            
        /* Converts the history entry's book's status from true/false to In/Out 
           & adds it to the string array that will be returned */
        if (currHistoryEntry.getBookStatus()) historyTableEntry [6] = "In";
        else historyTableEntry[6] = "Out";
        
        return historyTableEntry; // Returns said string array
    }
    
    /* Formats the books borrowed by genre part of the statistics and returns 
       the formatted statistics in a string array */
    private static String [] buildBooksBorrowedList(long rawStatistics []) {
        // Creates an array to contain the non-ordered list of formatted stats
        String [] booksBorrowedGenreArr = new String [25];
        
        // Formats the first stat (Not a genre so separate)
        booksBorrowedGenreArr[0] = "All - " + rawStatistics[0];
        
        /* Iterates through each of the genres and uses that to format each
           stat */
        for (int i = 1; i < booksBorrowedGenreArr.length; i++) {
            booksBorrowedGenreArr[i] = GENREARR[i - 1] + " - " 
                    + rawStatistics[i];
        }
        
        /* Creates an array containing only the raw statistics required for this
           part of the statistics */
        long partialStatistics [] = new long[25];
        System.arraycopy(rawStatistics, 0, partialStatistics
                , 0, partialStatistics.length);
        
        // Gets the order this part of the statistics should be in
        int [] order = orderOfArray(partialStatistics);
        
        // Creates an array that will contain the formatted stats in order
        String [] returnArr = new String [25];
        
        // Copies the first stat over (not a genre (total) so not in order)
        returnArr[0] = booksBorrowedGenreArr[0];
        
        /* Iterates through each of the stats and puts it in order in the 
           ordered array */
        for (int i = 1; i < booksBorrowedGenreArr.length; i++) {
            returnArr[i] = booksBorrowedGenreArr[order[i - 1]];
        }
        
        return returnArr; // Returns the ordered array
    }
    
    /* Formats the average loan length by genre part of the statistics and
       returns the formatted statistics in a string array */
    private static String[] buildLengthLoanList(long rawStatistics []) {
        // Creates an array to contain the non-ordered list of formatted stats
        String [] lengthLoanGenreArr = new String [25];
        
        // Formats the first stat (Not a genre (total of all) so separate)
        lengthLoanGenreArr[0] = "All - " + formatSeconds(rawStatistics[25]);
        
        /* Iterates through each of the genres and uses that to format each
           stat */
        for (int i = 1; i < lengthLoanGenreArr.length; i++) {
            lengthLoanGenreArr[i] = GENREARR[i - 1] + " - " 
                    + formatSeconds(rawStatistics[i + 25]);
        }
        
        /* Creates an array containing only the raw statistics required for this
           part of the statistics */
        long partialStatistics [] = new long[25];
        System.arraycopy(rawStatistics, 25, partialStatistics
                , 0, partialStatistics.length);
        
        // Gets the order this part of the statistics should be in
        int [] order = orderOfArray(partialStatistics);
        
        // Creates an array that will contain the formatted stats in order
        String [] returnArr = new String [25];
        
        // Copies the first stat over (not a genre (total) so not in order)
        returnArr[0] = lengthLoanGenreArr[0];
        
        /* Iterates through each of the stats and puts it in order in the 
           ordered array */
        for (int i = 1; i < lengthLoanGenreArr.length; i++) {
            returnArr[i] = lengthLoanGenreArr[order[i - 1]];
        }
        
        return returnArr; // Returns the ordered array
    }
    
    /* Gets the order the given number array in the order of highest to lowest;
       the order is returned in an array containing the positions of the 
       original array in the new order */
    private static int [] orderOfArray(long array []) {
        /* Creates the array that will hold the position in the old array
           (24 as that is how many genres there are (each part will only be 
           ordering 24 things)) */
        int [] order = new int [24];
        
        // Sets the default order in the array to 1-23
        for (int i = 0; i < order.length; i++) {
            order[i] = i + 1;
        }
        
        /* Iterates through each position in the original array and checks if
           it is higher than each other position in the original array but it 
           iterates through each other position in the original array using the
           order in the order array so that it will organise the order array 
           into highest to lowest, instead of just checking if the current 
           position is higher than every other position in the array, this 
           allows the ability to put all of it in the order of highest to lowest
           rather than just getting the highest or set top amount */
        for (int i = 1; i < array.length; i++) {
            /* Iterates through each position (j) in the order and checks if the
               entry at the current position (i) is higher than each position in
               the order (j) */
            for (int j = 0; j < order.length; j++) {
                /* Checks whether the entry at the current position (i) is
                   higher than the entry at the position in the order (order[j])
                */
                if (array[i] > array[order[j]]) {
                    /* Creates a temporary array to store the changes made to
                       the order */
                    int [] tempOrder = new int [24];
                    
                    // Moves the original order over to the temporary order
                    System.arraycopy(order, 0, tempOrder, 0
                            , order.length);
                    
                    /* Iterates through each entry in the order to shift them up
                       from where the change is made, and removes any other 
                       instance of the position */
                    for (int k = j; k < 24; k++) {
                        if (k + 1 < i) tempOrder[k + 1] = order[k];
                        if (k + 1 > i) tempOrder[k] = order[k];
                    }
                    
                    /* Replaces the old position (order[j]) in this place (j) 
                       (was shifted up) with the new position (i) in the place
                       (order[j]) */
                    tempOrder[j] = i;
                    
                    // Moves the changes over to the proper array of orders
                    order = tempOrder;
                    
                    /* Breaks from the j for cycle as current position will be
                       higher than the rest and it would just replace all of the
                       position if it continued */
                    break;
                }
            }
        }
        
        return order; // Returns the array of the original position in order
    }
    
    /* Formats the given number of seconds to a string that separates the time
       by days (d), hours (h), minutes (m), and then seconds (s) */
    private static String formatSeconds(long seconds) {
        // Checks if is any time to format (if not just returns 0d as neater)
        if (seconds == 0) return "0d";
        
        // Gets the days
        long aveTotalMinutes = seconds / 60;
        long aveTotalHours = aveTotalMinutes / 60;
        long aveTotalDays = aveTotalHours / 24;
        
        // Gets the seconds (remainder of earlier division to get to days)
        long aveSeconds = seconds % 60;
        
        // Gets the minutes (remainder of earlier division)
        long aveMinutes = aveTotalMinutes % 60;
        
        // Gets the hours (remainder)
        long aveHours = aveTotalHours % 24;
        
        /* Returns the days, hours, minutes, seconds in a string in the format:
           DDDd HHm, MMm, SSs  (can be more than 3 digits of days) */
        return "" + aveTotalDays + "d " + aveHours + "h " 
              + aveMinutes + "m " + aveSeconds + "s";
    }
}
