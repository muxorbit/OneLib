package obj;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class HistoryEntry {
    // Variable
    private int historyID, bookID, memberID;
    private boolean bookStatus;
    private LocalDateTime checkOutDate, checkInDate;

    // Constructor for when the book hasn't been checked back in
    public HistoryEntry(int hID, int bID, boolean bStatus, LocalDateTime cOD
        , int mID) {
        this.historyID = hID;
        this.bookID = bID;
        this.memberID = mID;
        this.bookStatus = bStatus;
        this.checkOutDate = cOD;
        this.checkInDate = null;
    }

    // Constructor for a history entry that has already been checked in
    public HistoryEntry(int hID, int bID, boolean bStatus, LocalDateTime cOD
            , LocalDateTime cID, int mID) {
        this.historyID = hID;
        this.bookID = bID;
        this.memberID = mID;
        this.bookStatus = bStatus;
        this.checkOutDate = cOD;
        this.checkInDate = cID;
    }

    // Getters
    public int getHistoryID() {
        return historyID;
    }

    public int getBookID() {
        return bookID;
    }

    public int getMemberID() {
        return memberID;
    }

    public boolean getBookStatus() {
        return bookStatus;
    }

    public LocalDateTime getCheckOutDate() {
        return checkOutDate;
    }

    public LocalDateTime getCheckInDate() {
        return checkInDate;
    }
    
    // Setters
    public void setHistoryID(int historyID) {
        this.historyID = historyID;
    }

    public void setBookID(int bookID) {
        this.bookID = bookID;
    }

    public void setMemberID(int memberID) {
        this.memberID = memberID;
    }

    public void setBookStatus(boolean bookStatus) {
        this.bookStatus = bookStatus;
    }

    public void setCheckOutDate(LocalDateTime checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public void setCheckInDate(LocalDateTime checkInDate) {
        this.checkInDate = checkInDate;
    }
    
    /* Returns in a var^var so that the toString can be searched whilst not 
       including searching the variable names */
    @Override
    public String toString() {
        /* Checks if the book is checked in or out to output "out"/"in" instead
           of outputing true/false (so that user can't search for true/false) 
           (false = checked out; true = checked in) */
        if (bookStatus = false) { 
            return historyID + "^" + bookID + "^" + memberID + "^Out^" 
                    + checkOutDate + "^" + checkInDate;
        } else {
            return historyID + "^" + bookID + "^" + memberID + "^In^" 
                    + checkOutDate + "^" + checkInDate;
        }
    }
    
    public void checkInBook() {
        // Updates the check in status to show that the book has been checked in
        bookStatus = true;
        
        // Updates the check in date to that of when the method is run
        checkInDate = LocalDateTime.now();
        
        // Converts the date to the correct format for the database
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy"
            + " hh:mm:ss a");
        String locDateStr = dtf.format(checkInDate);
        
        // Updating database to reflect changes
        String changes[] = new String[1];
        changes[0] = "CheckInDate=#" + locDateStr + "#";
        String conditions = "WHERE HistoryID=" + historyID;
        main.DatabaseManager.update("tblHistory", changes, 
                conditions);
    }
    
}
