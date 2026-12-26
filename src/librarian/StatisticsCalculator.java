package librarian;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import static main.Utilities.FROMACCESSFORMATTER;

/**
 *
 * @author muxorbit
 * OneLib
 */

public class StatisticsCalculator {
    // Constants
    public static final int NUMBERSTATISTICS = 5;
    public static final String[] EMPTY = {};
    
    /* Calculates all of the statitics for the library and returns them in a 
       string array that can then be used to display them to the user */
    public static String [] calcStatistics() {
        /* Statistic order: Ave Loan Length; Ave. loans per day; Top 3 Genres;
           Top 3 Loan & Return hours; Top 3 Books */
        String returnArr [] = new String[NUMBERSTATISTICS];
        // Ave loan length
        returnArr[0] = calcAveLoanLength();
        
        // Loads dates for Loans/d & top 3 Loans & returns/h
        String fieldsLoans [] = {"CheckOutDate"};
        ArrayList<ArrayList<String>> DBLoans = main.DatabaseManager.select(
                "tblHistory", fieldsLoans, 0, false
                , EMPTY, "", EMPTY, "");
        
        String fieldsReturns [] = {"CheckInDate"};
        ArrayList<ArrayList<String>> DBReturns = main.DatabaseManager.select(
                "tblHistory", fieldsReturns, 0, false
                , EMPTY, "", EMPTY, 
                "WHERE BookStatus=true");
        
        int numHourCheckIns [] = new int[24];
        int numHourCheckOuts [] = new int[24];
        int numDayWeekCheckOuts [] = new int[7];
        
        // Goes through each of the CheckOutDates to get loans per hour/day
        for (ArrayList<String> DBLoan : DBLoans) {
            // Loans per hour
            // Converts strings into proper dates
            LocalDateTime checkOutDate = LocalDateTime.parse(
                    DBLoan.get(0), FROMACCESSFORMATTER);
            // Checks which hour is the current date and adds to its counter
            for (int j = 0; j < 24; j++) {
                if (checkOutDate.getHour() == j) {
                    numHourCheckOuts[j]++;
                }
            }
            // Checks which day is teh current date and adds to its counter
            for (int j = 1; j <= 7; j++) {
                if (checkOutDate.getDayOfWeek() == DayOfWeek.of(j)) {
                    numDayWeekCheckOuts[j - 1]++;
                }
            }
        }
        
        // Goes through each of the CheckInDates to get returns per hour
        for (ArrayList<String> DBReturn : DBReturns) {
            // Returns per hour
            LocalDateTime checkInDate = LocalDateTime.parse(
                    DBReturn.get(0), FROMACCESSFORMATTER);
            // Checks which hour is the current date and adds to its counter
            for (int j = 0; j < 24; j++) {
                if (checkInDate.getHour() == j) {
                    numHourCheckIns[j]++;
                }
            }
        }
        // Top 3 hours for loans & returns
        returnArr[3] = top3Hours(numHourCheckIns, numHourCheckOuts);
        
        // Ave. book loans per day of the week
        returnArr[1] = aveBookLoans(numDayWeekCheckOuts);
    
        // Top 3 Genres
        returnArr[2] = calcTop3Genres();
        
        // Top 3 books
        returnArr[4] = calcTop3Books();
        
        return returnArr;
    }
    
    // Gets the average length of a loan
    private static String calcAveLoanLength() {
        // Loads required data from database
        String checkOutDateAveStr = main.DatabaseManager.getAvg("tblHistory"
                , "CheckOutDate", "WHERE BookStatus=true");
        String checkInDateAveStr = main.DatabaseManager.getAvg("tblHistory"
                , "CheckInDate", "WHERE BookStatus=true");
        
        // Makes sure there were books that were checked out
        int numCheckedIn = main.DatabaseManager.count("tblHistory"
                , "*", "WHERE BookStatus=true");
        if (numCheckedIn <= 0) return "0d";
        
        // Converts strings into proper dates
        LocalDateTime checkOutDateAve = LocalDateTime.parse(
                checkOutDateAveStr, FROMACCESSFORMATTER);
        LocalDateTime checkInDateAve = LocalDateTime.parse(
                checkInDateAveStr, FROMACCESSFORMATTER);
        
        // Gets the difference between the dates
        long secondsDiff = ChronoUnit.SECONDS.between(
                checkOutDateAve, checkInDateAve);
        
        // Converts seconds to days, hours, mins, secs 
        long aveTotalMinutes = secondsDiff / 60;
        long aveTotalHours = aveTotalMinutes / 60;
        long aveTotalDays = aveTotalHours / 24;
           
        long aveSeconds = secondsDiff % 60;
        long aveMinutes = aveTotalMinutes % 60;
        long aveHours = aveTotalHours % 24;
        
        /* Builds and returns a string with the d,h,m,s that were previously 
           calculated */
        return "" + aveTotalDays + "d " + aveHours + "h " 
                + aveMinutes + "m " + aveSeconds + "s";
    }
    
    // Gets the 3 hours with the most loans & returns
    private static String top3Hours(int numHourCheckIns[]
            , int numHourCheckOuts[]) {
        // Adds loans & returns per hour so both are represented
        int numHourCheckInOut [] = new int [24];
        for (int i = 0; i < numHourCheckInOut.length; i++) {
            numHourCheckInOut[i] = (numHourCheckIns[i] 
                    + numHourCheckOuts[i]);
        }
        
        // Calculates the top 3 hours
        int top1Hour = 0;
        int top2Hour = 0;
        int top3Hour = 0;
        
        /* Checks if each hour is bigger than the others and if so shifts the
           others down */
        for (int i = 0; i < numHourCheckInOut.length; i++) {
            if (numHourCheckInOut[i] > numHourCheckInOut[top1Hour]) {
                top3Hour = top2Hour;
                top2Hour = top1Hour;
                top1Hour = i;
            } else if (numHourCheckInOut[i] > numHourCheckInOut[top2Hour]) {
                top3Hour = top2Hour;
                top2Hour = i;
            } else if (numHourCheckInOut[i] > numHourCheckInOut[top3Hour]) {
                top3Hour = i;
            }
        }
        
        /* Adds the top 3 hours and the number of loans & returns for the hour
           to the array */
        return "[" + top1Hour + ":00 - " 
                + numHourCheckInOut[top1Hour] + ", " + top2Hour + ":00 - "
                + numHourCheckInOut[top2Hour] + ", " + top3Hour + ":00 - "
                + numHourCheckInOut[top3Hour] + "]";
    }
    
    // Gets the average number of loans per day of the week
    private static String aveBookLoans(int [] numDayWeekCheckOuts) {
        // Adds each day and its number of loans to the array
        String DayOfTheWeek [] = {"Monday - ", "Tuesday - ", "Wednesday - "
                , "Thursday - ", "Friday - ", "Saturday - ", "Sunday - "};
        String aveBookLoans = "[" + DayOfTheWeek[0] + numDayWeekCheckOuts[0];
        for (int i = 1; i < numDayWeekCheckOuts.length; i++) {
            aveBookLoans += ", " + DayOfTheWeek[i] + numDayWeekCheckOuts[i];
        }
        aveBookLoans += "]";
        return aveBookLoans;
    }
    
    // Gets the 3 most popular genres
    private static String calcTop3Genres() {
        // Add if to check if there are books
        String fields[] = {"BookGenre", "SUM(BookCheckOutTimes)"};
        String group[] = {"BookGenre"};
        String order[] = {"SUM(BookCheckOutTimes) DESC"};
        ArrayList<ArrayList<String>> DB = main.DatabaseManager.select(
                "tblBooks", fields, 3, false, group, ""
                , order, "");
        
        // Outputs a smaller amount of genres if there is less than 3 being used
        if (DB.isEmpty()) return "";
        if (DB.size() == 1) return "[" + DB.get(0).get(0) + " - " 
                + DB.get(0).get(1) + "]";
        if (DB.size() == 2) return "[" + DB.get(0).get(0) + " - " 
                + DB.get(0).get(1) + ", " + DB.get(1).get(0)
                + " - " + DB.get(1).get(1) + "]";
        
        return "[" + DB.get(0).get(0) + " - " 
                + DB.get(0).get(1) + ", " + DB.get(1).get(0)
                + " - " + DB.get(1).get(1) + ", " 
                + DB.get(2).get(0) + " - " 
                + DB.get(2).get(1) + "]";
    }
    
    // Gets the bookIDs of the 3 most popular books
    private static String calcTop3Books() {
        String fieldsBooks[] = {"BookID", "BookCheckOutTimes"};
        String orderBooks [] = {"BookCheckOutTimes DESC"};
        ArrayList<ArrayList<String>> DBBooks = main.DatabaseManager.select(
                "tblBooks", fieldsBooks, 3, true, EMPTY
                , "", orderBooks, "");
        
        // Outputs a smaller amount of books if there are less than 3
        if (DBBooks.isEmpty()) return "";
        if (DBBooks.size() == 1) return "[" + DBBooks.get(0).get(0) 
                + "]";
        if (DBBooks.size() == 2) return "[" + DBBooks.get(0).get(0) 
                + ", " + DBBooks.get(1).get(0) + "]";
        
        return "[" + DBBooks.get(0).get(0) + ", " 
                + DBBooks.get(1).get(0) + ", "
                + DBBooks.get(2).get(0) + "]";
    }
    
}
