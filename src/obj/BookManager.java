package obj;

import java.util.Arrays;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class BookManager {
    // Variables
    private Book bookArr[];
    private int numberBooks;

    public BookManager() {
        // Loads books from database
        String empty[] = new String[0];
        String DB[][] = main.DatabaseManager.select("tblBooks"
                , empty, 0, false, empty, ""
                , empty, "");
        // Prepares variables to store data from database
        bookArr = new Book [DB.length];
        numberBooks = 0;
        
        // Saves the data from each row in the table into a new Book in bookArr
        for (int i = 0; i < DB.length; i++) {
            int bookID = Integer.parseInt(DB[i][0]);
            int ISBN = Integer.parseInt(DB[i][1]);
            String title = DB[i][2];
            String author = DB[i][3];
            boolean status = Boolean.parseBoolean(DB[i][4]);
            int checkOutTimes = Integer.parseInt(DB[i][5]);
            String genre = DB[i][6];
            
            bookArr[i] = new Book(bookID, ISBN, checkOutTimes, title
                    , author, genre, status);
            numberBooks++;
        }
    }

    // Getters
    public Book[] getBookArr() {
        return bookArr;
    }

    public Book getBook(int pos) {
        if (pos < numberBooks && pos >= 0) {
            return bookArr[pos];
        } else return null;
    }
    
    public int getNumberBooks() {
        return numberBooks;
    }

    // Setter
    public void setBookArr(Book[] bArr) {
        this.bookArr = bArr;
        this.numberBooks = bArr.length; // Sets to new length
        saveBooks();
    }

    @Override
    public String toString() {
        return "BookManager:\nbookArr = " + Arrays.toString(bookArr) 
                + "\nnumberBooks = " + numberBooks;
    }
    
    // Adds a new book
    public void addBook(int bookID, int ISBN, String title, String author
            , boolean status, int cOT, String genre) {
        // Creates temp bigger array (so can add another entry to the array)
        Book temp [] = new Book[numberBooks + 1];
        // Moves the exisitng books to the new array
        for (int i = 0; i < numberBooks; i++) {
            temp[i] = bookArr[i];
        }
        
        // Adds the new entry
        temp[numberBooks] = new Book(bookID, ISBN, cOT, title, author, genre
                , status);
        numberBooks++; // Update to include new book
        
        bookArr = temp; // Saves temporary array into the normal array
        saveBooks();
    }
 
    // Removes the book at the given position
    public void removeBook(int pos) {
        // Checks if the position given is valid, if not returns from the method
        if (pos >= numberBooks || pos < 0) {
            return;
        }
        
        numberBooks--; // Update to reflect removal
        // Creates a temporary array to store a smaller version of the array
        Book bookArrTemp[] = new Book[numberBooks];
        
        // Moves from old to new array (excluding one to be deleted)
        for (int i = 0; i < bookArr.length; i++) {
            if (i < pos) bookArrTemp[i] = bookArr[i];
            if (i > pos) bookArrTemp[i - 1] = bookArr[i];
        }
        
        // Saves the temporary array to the new array
        bookArr = bookArrTemp;
        saveBooks();
    }
    
    // Searchs all the Books for the given query
    public Book[] searchHistory(String query) {
        // Creates temp array with max pos books returned
        Book[] temp = new Book[numberBooks];
        int tempNumBooks = 0; // Counts how many books have been found
        
        // Searches for the data
        for (int i = 0; i < numberBooks; i++) {
            String data = bookArr[i].toString();
            // Checks if the query contains the forbidden char & return if so
            if (query.contains("^")) return null;
            if (data.contains(query)) {
                temp[tempNumBooks] = bookArr[i];
                tempNumBooks++;
            }
        }
        
        // Creates smaller array with just the number of books found
        Book[] returnArr = new Book[tempNumBooks];
        // Moves to the new array
        for (int i = 0; i < tempNumBooks; i++) {
            returnArr[i] = temp[i];
        }
        return returnArr;
    }
    
    // Find the first available bookID
    public int findAvailableBookID() {
        // No worry of not finding one as there are infinite IDs
        int availableID = 0; // Starts at lowest possible num
        // Checks if the current ID is used, if so checks the next
        while (findBookIDPos(availableID) != -1) {
            availableID++;
        }
        // After finds one that not used it returns it
        return availableID;
    }
    
    // Finds the position in the database of the given bookID
    public int findBookIDPos(int ID) {
        // Searches each book in the array for the ID & returns pos if found
        for (int i = 0; i < numberBooks; i++) {
            int data = bookArr[i].getBookID();
            if (data == ID) {
                return i;
            }
        }
        return -1;
    }
    
    // Saves bookArr into the database
    private void saveBooks() {
        // Deletes all current entries
        main.DatabaseManager.delete("tblBooks", "");
        
        // Saves each entry in the array
        for (int i = 0; i < bookArr.length; i++) {
            
            // Creates an empty array to show that all columns will be entered
            String columns [] = new String [0];
            
            // Values to be inserted
            String values [] = new String [7];
            values[0] = "" + bookArr[i].getBookID();
            values[1] = "" + bookArr[i].getISBN();
            values[2] = "\"" + bookArr[i].getTitle() + "\"";
            values[3] = "\"" + bookArr[i].getAuthor() + "\"";
            values[4] = "" + bookArr[i].getStatus();
            values[5] = "" + bookArr[i].getCheckOutTimes();
            values[6] = "\"" + bookArr[i].getGenre() + "\"";
            
            // Inserts data into database
            main.DatabaseManager.insert("tblBooks", columns, values
                    , "");
        }
    }
}
