package obj;

import java.util.Arrays;
import static main.Utilities.isLong;
import static main.Utilities.violationChecker;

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
            String ISBN = DB[i][1];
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
    public void addBook(int bookID, String ISBN, String title, String author
            , boolean status, int cOT, String genre) {
        // Creates temp bigger array (so can add another entry to the array)
        Book temp [] = new Book[numberBooks + 1];
        // Moves the exisitng books to the new array
        System.arraycopy(bookArr, 0, temp, 0
                , numberBooks);
        
        // Adds the new entry
        temp[numberBooks] = new Book(bookID, ISBN, cOT, title, author, genre
                , status);
        numberBooks++; // Update to include new book
        
        bookArr = temp; // Saves temporary array into the normal array\
        System.out.println(Arrays.toString(bookArr));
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
        System.arraycopy(temp, 0, returnArr, 0
                , tempNumBooks);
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
    
    /* Checks whether the given string is a valid genre (In the program's list
       of genres) */
    public static boolean genreChecker(String genre) {
        // Makes sure isn't violating the rules
        if (!violationChecker(genre)) return false;
        
        // Prepares variables
        boolean genreFound = false;
        String genres [] = {"Adventure stories", "Classics", "Crime"
                , "Fairy tales, fables, and folk tales", "Fantasy"
                , "Historical fiction", "Horror", "Humour and satire"
                , "Literary fiction", "Mystery", "Poetry", "Plays", "Romance"
                , "Science fiction", "Short stories", "Thrillers", "War"
                , "Women’s fiction", "Young adult", "Autobiography and memoir"
                , "Biography", "Essays", "Non-fiction novel", "Self-help"};
        
        /* Checks if the genre matches any of the genre's in the list of 
           accepted genres and if it does it will update the genreFound var to 
           show that it does match one (true) and breaks from the search*/
        for (int i = 0; i < genres.length; i++) {
            if (genre.equals(genres[i])) {
                genreFound = true;
                break;
            }
        }
        
        // Returns whether the genre is valid or not (if it was found)
        return genreFound;
    }
    
    // Checks whether the given string is a valid ISBN number
    public static boolean ISBNChecker(String ISBN) {
        // Makes sure the it doesn't violate any of the rules
        ISBN = ISBN.replace("-", "");
        if (!violationChecker(ISBN)) return false;
        
        // Makes sure that it is a valid number
        ISBN = ISBN.toUpperCase();
        String ISBNLong = ISBN.replace("X", "10");
        if (!isLong(ISBNLong)) return false;
        
        // Returns whether it is a valid 10/13 digit ISBN
        return switch (ISBN.length()) {
            case 10 -> check10DigitISBN(ISBN);
            case 13 -> check13DigitISBN(ISBN);
            default -> false;
        };
    }
    
    // Returns whether the given ISBN is a valid 10 digit ISBN
    private static boolean check10DigitISBN(String ISBN) {
        // Makes sure it is a 10 digit ISBN
        System.out.println("10");
        if (ISBN.length() != 10) return false;
        
        int sum = 0;
        
        /* Iterates through each number in the ISBN and then times it by its 
           position in the ISBN and adds that to the sum of the ISBN (that will 
           be used to calc the check digit to be compared) */
        for (int i = 0; i < 9; i++) {
            sum += (i + 1) * (ISBN.charAt(i) - '0');
        }
        
        /* Checks whether the ISBN check digit is an X (represents 10) or a num
           and then returns whether the calculated check digit is equal to the
           actual digit in the ISBN*/
        return switch (ISBN.charAt(9)) {
            case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' -> 
                sum % 11 == (ISBN.charAt(9) - '0');
            case 'X' -> sum % 11 == 10;
            default -> false;
        };
    }
    
    // Returns whether the given ISBN is a valid 13 digit ISBN
    private static boolean check13DigitISBN(String ISBN) {
        System.out.println("13");
        // Makes sure it is a 13 digit ISBN
        if (ISBN.length() != 13) return false;
        
        int sum = 0;
        
        /* Interates through each number in the ISBN and then checks if it's 
           position in the ISBN is even (*3) or odd (*1) and then times in by 
           the required number for that type (even/odd) and adds it that to the
           sum of the ISBN*/
        for (int i = 1; i < 14; i++) {
            if (i % 2 == 1) {
                sum += 1 * (ISBN.charAt(i - 1) - '0');
            } else {
                sum += 3 * (ISBN.charAt(i - 1) - '0');
            }
        }
        
        /* Because the 13 digit ISBN's sum has to be divisible by to 10 to be 
           valid it returns whether it is divisible by 10 (will give 0 
           remainder) */
        System.out.println(sum);
        return sum % 10 == 0;
    }
    
    // Saves bookArr into the database
    private void saveBooks() {
        // Deletes all current entries
        main.DatabaseManager.delete("tblBooks", "");
        
        // Saves each entry in the array
        for (Book bookArr1 : bookArr) {
            // Creates an empty array to show that all columns will be entered
            String columns [] = new String [0];
            // Values to be inserted
            String values [] = new String [7];
            values[0] = "" + bookArr1.getBookID();
            values[1] = "\"" + bookArr1.getISBN() + "\"";
            values[2] = "\"" + bookArr1.getTitle() + "\"";
            values[3] = "\"" + bookArr1.getAuthor() + "\"";
            values[4] = "" + bookArr1.getStatus();
            values[5] = "" + bookArr1.getCheckOutTimes();
            values[6] = "\"" + bookArr1.getGenre() + "\"";
            
            System.out.println(Arrays.toString(values));
            // Inserts data into database
            main.DatabaseManager.insert("tblBooks", columns, values
                    , "");
        }
    }
}
