package obj;

import static main.Utilities.getDueDate;

/**
 *
 * @author muxorbit
 * OneLib
 */

public class Book {
    // Variables
    private int bookID, checkOutTimes;
    private String title, author, genre, ISBN;
    private boolean status;

    // Constructor
    public Book(int ID, String ISBN, int cOT, String title, String author
            , String genre, boolean status) {
        this.bookID = ID;
        this.ISBN = ISBN;
        this.checkOutTimes = cOT;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.status = status;
    }
    
    // Getters
    public int getBookID() {
        return bookID;
    }

    public String getISBN() {
        return ISBN;
    }

    public int getCheckOutTimes() {
        return checkOutTimes;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public boolean getStatus() {
        return status;
    }
    
    // Setters
    public void setBookID(int bookID) {
        this.bookID = bookID;
    }

    public void setISBN(String ISBN) {
        this.ISBN = ISBN;
    }

    public void setCheckOutTimes(int checkOutTimes) {
        this.checkOutTimes = checkOutTimes;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public String toString() {
        // Converts the status in true/false to in/out via if statement
        if (status) {
            return bookID + "^" + ISBN 
                + "^" + checkOutTimes + "^" + title + "^" + author + "^" 
                + genre + "^In";
        } else {
            return bookID + "^" + ISBN 
                + "^" + checkOutTimes + "^" + title + "^" + author + "^" 
                + genre + "^Out";
        }
    }
    
    /* Variant of toString that is used to get the books data so that it can be
       searched by a member */
    public String getMemberSearchData(int memberID) {
        // Converts the status in true/false to in/out via if statement
        if (status) {
            return bookID + "^" + ISBN 
                + "^" + getDueDate(bookID, memberID) + "^" + title + "^"
                + author + "^" + genre + "^In";
        } else {
            return bookID + "^" + ISBN 
                + "^" + getDueDate(bookID, memberID) + "^" + title + "^"
                + author + "^" + genre + "^Out";
        }
    }
    
    public void checkOutBook() {
        // Makes sure the book was already checked in before checking out
        if (this.status = true) {
            this.status = false;
            this.checkOutTimes += 1;
        }
        
    }
    
}
