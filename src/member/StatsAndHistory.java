package member;

import java.util.Arrays;
import static main.Utilities.genreArr;
import static main.Utilities.userManager;

/**
 *
 * @author Djkcool
 * OneLib
 * Back-end of StatsAndHistoryUI
 */

public class StatsAndHistory {
    /* Gets the statistics for the Member with the given username and then 
       returns the formatted version of them in a 2D array (part, statistic) */
    public static String [][] buildStatisticsList(String username) {
        // Updates the Member's statistics
        userManager.getMember(userManager.findMemberUnamePos(username))
                .updateStatistics();
        
        // Gets the statistics in the raw format
        long [] rawStatistics = userManager.getMember(
                userManager.findMemberUnamePos(username))
                .getStatisticsArr();
        
        // Creates an array that will contain the formatted statistics
        String [][] statisticsArr = new String [2][25];
        
        // Formats the statistics for the books borrowed by genre list
        statisticsArr[0] = buildBooksBorrowedList(rawStatistics);
        
        // Formats the statistics for the ave length loaned by genre list
        statisticsArr[1] = buildLengthLoanList(rawStatistics);
        
        // Returns the array with the formatted statistics
        return statisticsArr;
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
            booksBorrowedGenreArr[i] = genreArr[i - 1] + " - " 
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
            lengthLoanGenreArr[i] = genreArr[i - 1] + " - " 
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
