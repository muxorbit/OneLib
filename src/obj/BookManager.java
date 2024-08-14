package obj;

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
        if (pos < numberBooks) {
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
    }

    @Override
    public String toString() {
        return "BookManager:\nbookArr = " + bookArr + "\nnumberBooks = " 
                + numberBooks;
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
    }
    
}
