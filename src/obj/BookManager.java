package obj;

import java.util.ArrayList;
import java.util.Arrays;
import main.DatabaseManager;
import static main.Utilities.GENREARR;
import static main.Utilities.containsDigits;
import static main.Utilities.getDueDate;
import static main.Utilities.historyManager;
import static main.Utilities.isWholeNumber;
import static main.Utilities.lengthChecker;
import static main.Utilities.requestManager;
import static main.Utilities.userManager;
import static main.Utilities.violationChecker;

/**
 *
 * @author muxorbit
 * OneLib
 */

public class BookManager {
    // Variables
    private Book bookArr[];
    private int numberBooks;

    public BookManager() {
        // Loads books from database
        String empty[] = new String[0];
        ArrayList<ArrayList<String>> DB = main.DatabaseManager.select(
                "tblBooks", empty, 0, false, empty
                , "", empty, "");
        // Prepares variables to store data from database
        bookArr = new Book [DB.size()];
        numberBooks = 0;
        
        // Saves the data from each row in the table into a new Book in bookArr
        for (int i = 0; i < DB.size(); i++) {
            int bookID = Integer.parseInt(DB.get(i).get(0));
            String ISBN = DB.get(i).get(1);
            String title = DB.get(i).get(2);
            String author = DB.get(i).get(3);
            boolean status = Boolean.parseBoolean(DB.get(i).get(4));
            int checkOutTimes = Integer.parseInt(DB.get(i).get(5));
            String genre = DB.get(i).get(6);
            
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
    
    // Adds a new book (checks given data first)
    public String addBook(int bookID, String ISBN, String title, String author
            , boolean status, int cOT, String genre) {
        // Creates temp bigger array (so can add another entry to the array)
        Book temp [] = new Book[numberBooks + 1];
        // Moves the exisitng books to the new array
        System.arraycopy(bookArr, 0, temp, 0
                , numberBooks);
        
        // Makes sure that the title and author aren't too long to be stored
        if (!lengthChecker(title, 250, 1)) return "Length; Title";
        if (!lengthChecker(author, 250, 1)) return "Length; Author";
        
        // Makes sure the author doesn't violate any rules
        if (!violationChecker(author)) return "Violation; Author";
        
        /* Not checking title as many book titles contain things that would 
           violate the rules like () or "" or + or = etc. and so by checking
           book titles for violations many books with these characters in their
           titles would be blocked; This should not cause any problems as books
           can only be added by Librarians (who are trusted to be disciplined 
           and shouldn't try to violate any rules) and even if they tried to do
           anything because the program uses prepared statements there should be
           no issues relating to SQL injection and so the symbols can be 
           accepted */
        
        /* Checks the ISBN and genre with their own specific checkers for 
           violations and whether they are in the correct format (ISBN) or are
           approved (genre) */
        if (!obj.BookManager.ISBNChecker(ISBN)) return "Invalid; ISBN";
        if (!obj.BookManager.genreChecker(genre)) return "Invalid; Genre";
        
        /* Checks if there are is a request with the ISBN of the book being 
           added, if there is then it will set the request's ownership status 
           to owned */
        requestManager.updateOwnership(ISBN, true);
        
        // Adds the new entry
        temp[numberBooks] = new Book(bookID, ISBN, cOT, title, author, genre
                , status);
        numberBooks++; // Update to include new book
        
        bookArr = temp; // Saves temporary array into the normal array
        saveBooks();
        return "Successful";
    }
    
    // Updates the book with the given ID with the given data (checks first)
    public String updateBook(int ID, String ISBN, String title, String author
            , boolean status, int checkOutTimes, String genre) {
        int pos = findBookIDPos(ID);
        Book currBook = bookArr[pos];
        // Makes sure that the title and author aren't too long to be stored
        if (!lengthChecker(title, 250, 1)) return "Length; Title";
        if (!lengthChecker(author, 250, 1)) return "Length; Author";
        
        // Makes sure the author don't have prohibited symbols or numbers
        if (!violationChecker(author)) return "Violation; Author";
        if (containsDigits(author)) return "Number violation; Author";
        
        /* Not checking title as there are many book titles that would cause
           violations - for more info see comment about this in the insert 
           method above */
        
        /* Checks the ISBN and genre with their own specific checkers for 
           violations and whether they are in the correct format (ISBN) or are
           approved (genre) */
        if (!ISBNChecker(ISBN)) return "Invalid; ISBN";
        if (!genreChecker(genre)) return "Invalid; Genre";
        
        // Checks whether checkOutTimes is in the correct range
        if (checkOutTimes < 0) return "Invalid; No. of check out times";
        
        // Checks if the title was updated and if so updates it in the book
        if (!currBook.getTitle().equals(title)) currBook.setTitle(title);
        
        // Checks if the author was updated and if so updates it in the book
        if (!currBook.getAuthor().equals(author)) {
            currBook.setAuthor(author);
        }
        
        /* Checks if the check in status was updated and if so updates it in the
           book and in the corresponding history entry if applicable */
        if (currBook.getStatus() != status) {
            /* Prepares variables to check whether a history entry is currently
               open for this book directly via the history database table*/
            String fields [] = {"HistoryID", "BookID", "BookStatus"};
            String empty [] = {};
            String conditions = "WHERE BookID=" + ID + " AND BookStatus=false";
            
            /* Searches for an open history entry for this book in the history
               database table*/
            ArrayList<ArrayList<String>> DB = DatabaseManager.select(
                    "tblHistory", fields, 0, false, empty
                    , "", empty, conditions);
            
            /* Checks if an open history entry was found & if so it gets the ID
               of said entry & checks in that entry; No need to check if the 
               updated status is going to be false as if it was it wouldn't
               effect anything & it wouldn't get this far either as the status 
               would be the same or it wouldn't find an open history entry */
            if (DB != null) {
                int historyID = Integer.parseInt(DB.get(0).get(0));
                historyManager.checkInEntry(historyManager.findHistoryIDPos(
                        historyID)); // Checks in entry
            }
            
            // Updates the status in the book
            currBook.setStatus(status);
        }
        
        /* Checks if the number of check out times was updated and if so 
           updates it in the book */
        if (currBook.getCheckOutTimes() != checkOutTimes) {
            currBook.setCheckOutTimes(checkOutTimes);
        }
        
        // Gets the original ISBN of the book
        String oldISBN = currBook.getISBN();
        
        // Gets whether the ISBN was edited
        boolean ISBNChanged = !oldISBN.equals(ISBN);
        
        /* If the ISBN was edited then it will set the book's ISBN to the new 
           ISBN and then check if there is a request with the edited ISBN, if 
           there is then it will set the request's ownership status to owned */
        if (ISBNChanged) {
            currBook.setISBN(ISBN); // Updates book's ISBN
            
            // Update ownership and run request checkes
            requestManager.updateOwnership(ISBN, true);
        }
        
        // Checks if the genre was updated and if so updates it in the book
        if (!currBook.getGenre().equals(genre)) currBook.setGenre(genre);
        
        bookArr[pos] = currBook; // Saves the updated book back into the array
        saveBooks(); // Saves the array to the database
        
        /* Checks if the ISBN was updated and if there is another book with the 
           given ISBN (that's why it's after the database update) and if it was
           updated and there isn't another book with the ISBN it will check if
           there is a request with the old ISBN and if there is then it will set
           the request to not owned as because of the update and lack of any 
           other book with the ISBN that ISBN is no longer owned */
        if (ISBNChanged && findBookISBNPos(oldISBN) == -1) {
            requestManager.updateOwnership(oldISBN, false);
        }
        
        return "Successful"; // Returns that the operation was successful
    }
 
    // Removes the book at the given position
    public void removeBook(int pos) {
        // Checks if the position given is valid, if not returns from the method
        if (pos >= numberBooks || pos < 0) {
            return;
        }
        
        // Gets the ISBN of the book being removed
        String ISBN = bookArr[pos].getISBN();
        int bookID = bookArr[pos].getBookID();
        
        /* Deletes any history entries with this book in the library's history
           and in each Member's history */
        historyManager.removeBookHistory(bookID);
        userManager.removeBookHistory(bookID);
        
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
        
        /* Checks if there are no other books with the removed book's ISBN & if
           there is a request with the ISBN of the book being removed, if there 
           is no other book with the ISBN and there is a request with the ISBN
           then it will set the request's ownership status to not owned */
        if (findBookISBNPos(ISBN) == -1) {
            requestManager.updateOwnership(ISBN, false);
        }
        
        saveBooks();
    }
    
    /* Updates the book with the given bookID's checked in status to a new
       status if that status is not the same as the book's current status */
    public void changeBookStatus(int bookID, boolean newStatus) {
        // Gets the position of the given bookID
        int pos = findBookIDPos(bookID);
        
        // Checks the ID was found, if not returns from method
        if (pos == -1) return;
        
        /* Checks if the book's status is different to the given status, if so
           updates its status to the new status and saves the change to the
           database */
        if (bookArr[pos].getStatus() != newStatus) {
            // Checks if book is being checked in or out and runs accordingly
            if (!newStatus) bookArr[pos].checkOutBook(); // Checks out book
            // Updates status (checks in book)
            else bookArr[pos].setStatus(newStatus); 
            saveBooks(); // Saves changes
        }
    }
    
    /* Resets the number of times every book was taken out, resets to 1 if taken
       out to be able to see who took the book out */
    public void resetCount() {
        for (Book bookArr1 : bookArr) { // Iterates through each book in the arr
            if (bookArr1.getStatus()) { // Checks if the book is in
                bookArr1.setCheckOutTimes(0); // Resets to 0 if in
            } else {
                bookArr1.setCheckOutTimes(1); // Resets to 1 if out
            }
        }
        
        saveBooks(); // Saves the changes to the database
    }
    
    // Searchs all the Books for the given query
    public Book[] searchBook(String query, int memberID) {
        // Creates temp array with max pos books returned
        Book[] temp = new Book[numberBooks];
        int tempNumBooks = 0; // Counts how many books have been found
        
        // Searches for the data
        for (int i = 0; i < numberBooks; i++) {
            /* Checks if the search is being done by a member (will have a valid
               memberID (not -1) and then gets search data according to what 
               data that user type has (memberSearchData for members, toString 
               for librarians) ;Converts data to a lower case string so that it
               can be compared regardles of case */
            String data; // Stored outside so can be accessed later
            if (memberID != -1)  {
                data = bookArr[i].getMemberSearchData(memberID).toLowerCase();
            } else {
                data = bookArr[i].toString().toLowerCase();
            }
            
            // Checks if the query contains the forbidden char & return if so
            if (query.contains("^")) return null;
            if (data.contains(query.toLowerCase())) {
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
    
    // Finds the position in the database of the first book with the given ISBN
    public int findBookISBNPos(String ISBN) {
        // Searches each book in the array for the ISBN & returns pos if found
        for (int i = 0; i < numberBooks; i++) {
            String data = bookArr[i].getISBN(); // Get curr book ISBN
            if (data.equals(ISBN)) { // Check if equal to given ISBN
                return i; // If is returns position of curr book
            }
        }
        
        // Returns -1 if no book was found with the given ISBN
        return -1;
    }
    
    
    // Checks whether the book with the given bookID is checked in or not
    public boolean isBookCheckedIn(int bookID) {
        int pos = findBookIDPos(bookID); // Conv ID to pos in array
        if (pos == -1) return false; // Returns false if not a valid bookID
        return bookArr[pos].getStatus(); // Get status and returns it
    }
    
    /* Gets the data from the given Book and formats it into a string of the
       correct format for the book table so that can be shown to the user */
    public static String [] buildBookTableEntry(Book currBook, int memberID) {
        // Prepares the array to hold the data for the Book
        String [] tableArr = new String [7];
        
        // Gets the data from the book and stores it
        tableArr[0] = currBook.getTitle();
        tableArr[1] = currBook.getAuthor();
        String bookID = "" + currBook.getBookID();
        tableArr[2] = bookID;
        tableArr[3] = currBook.getISBN();
        tableArr[4] = currBook.getGenre();
        
        /* Checks whether it is building the table for a member (by checking if 
           the ID is a valid memberID), if not it will build the table for 
           librarians to see (with the number of times the book was checked out)
           , if it is a member then it will add the due date of the book if the
           user checked the book out */
        if (userManager.findMemberIDPos(memberID) == -1) {
            tableArr[5] = "" + currBook.getCheckOutTimes();
        } else {
            tableArr[5] = getDueDate(Integer.parseInt(bookID)
                    , memberID);
        }
        
        /* Converts the books status from true/false to In/Out & adds it to the
           string array that will be returned */
        if (currBook.getStatus()) tableArr[6] = "In";
        else tableArr[6] = "Out";
        
        return tableArr; // Returns the array with the Book's data
    }
    
    /* Checks whether the given string is a valid genre (In the program's list
       of genres) */
    public static boolean genreChecker(String genre) {
        // Makes sure isn't violating the rules
        if (!violationChecker(genre)) return false;
        
        // Prepares variable
        boolean genreFound = false;
        
        /* Checks if the genre matches any of the genre's in the list of
        accepted genres and if it does it will update the genreFound var to
        show that it does match one (true) and breaks from the search*/
        for (String GENREARR1 : GENREARR) {
            if (genre.equals(GENREARR1)) {
                genreFound = true;
                break;
            }
        }
        
        // Returns whether the genre is valid or not (if it was found)
        return genreFound;
    }
    
    // Checks whether the given string is a valid ISBN number
    public static boolean ISBNChecker(String ISBN) {
        // Removes any formatting the user may have inputted it in with
        ISBN = ISBN.replaceAll("\\W", ""); // Dels all non let/num
        ISBN = ISBN.replaceAll("\\s", ""); // Dels spaces
        
        // Makes sure the it doesn't violate any of the rules
        if (!violationChecker(ISBN)) return false;
        
        // Makes sure that it is a valid number
        ISBN = ISBN.toUpperCase();
        String ISBNLong = ISBN.replace("X", "10");
        if (!isWholeNumber(ISBNLong)) return false;
        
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
            values[1] = bookArr1.getISBN();
            values[2] = bookArr1.getTitle();
            values[3] = bookArr1.getAuthor();
            values[4] = "" + bookArr1.getStatus();
            values[5] = "" + bookArr1.getCheckOutTimes();
            values[6] = bookArr1.getGenre();
            
            String valueTypes[] = {"int", "String", "String", "String"
                    , "boolean", "int", "String"};
            
            // Inserts data into database
            main.DatabaseManager.insert("tblBooks", columns, values
                    , valueTypes, "");
        }
    }
}
