package obj;

import java.util.Arrays;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class RequestManager {
    // Variables
    private Request requestArr [];
    private int numberRequests;

    // Constructor/Loader
    public RequestManager() {
        // Loads requests from database
        String empty[] = new String[0];
        String DB[][] = main.DatabaseManager.select("tblRequests"
                , empty, 0, false, empty, ""
                , empty, "");
        
        // Prepares variables to store data from database
        requestArr = new Request [DB.length];
        numberRequests = 0;
        
        // Saves each row in the table into a new Request in requestArr
        for (int i = 0; i < DB.length; i++) {
            int requestID = Integer.parseInt(DB[i][0]);
            String ISBN = DB[i][1];
            boolean owned = Boolean.parseBoolean(DB[i][2]);
            int requestAmount = Integer.parseInt(DB[i][3]);
            
            requestArr[i] = new Request(requestID, ISBN, requestAmount
                    , owned);
            numberRequests++;
        }
    }

    // Getters
    public Request[] getRequestArr() {
        return requestArr;
    }

    public Request getRequest(int pos) {
        if (pos < numberRequests && pos >= 0) {
            return requestArr[pos];
        } else return null;
    }
    
    public int getNumberRequests() {
        return numberRequests;
    }

    // Setter
    public void setRequestArr(Request[] rArr) {
        this.requestArr = rArr;
        this.numberRequests = rArr.length;
        saveRequests();
    }

    @Override
    public String toString() {
        return "RequestManager:\nrequestArr = " + Arrays.toString(requestArr)
                + "\nnumberRequests = " + numberRequests;
    }
    
    /* Adds a new Request with the given ID & ISBN, while the method gets the
       other variables */
    public String addRequest(int ID, String ISBN, int requestAmount) {
        /* Checks if the given ISBN is a valid ISBN, if not returns that it 
           isn't valid */
        if (!BookManager.ISBNChecker(ISBN)) return "Invalid";
        
        /* Checks if the Request has already been requested, if so increments 
           the request amount of that request */
        if (checkRequested(ISBN) != -1) {
            requestArr[checkRequested(ISBN)].addRequestAmount(
                    requestAmount);
            saveRequests();
            return "Successful";
        }
        
        // If the ID already exists it doesn't add it
        if (findRequestIDPos(ID) != -1) return "Invalid";
        
        // Creates temp bigger array (so can add another entry to the array)
        Request temp [] = new Request[numberRequests + 1];
        // Moves the exisitng requests to the new array
        System.arraycopy(requestArr, 0, temp, 0
                , numberRequests);
        
        // Adds the new entry
        temp[numberRequests] = new Request(ID, ISBN, requestAmount
                , checkOwned(ISBN));
        numberRequests++; // Update to include new request
        
        requestArr = temp; // Saves temporary array into the normal array
        saveRequests();
        
        // Returns that the operation was done successfully
        return "Successful";
    }
    
    // Removes the Request at the give pos
    public void removeRequest(int pos) {
        // Checks if the position given is valid, if not returns from the method
        if (pos >= numberRequests || pos < 0) {
            return;
        }
        
        numberRequests--; // Update to reflect removal
        // Creates a temporary array to store a smaller version of the array
        Request requestArrTemp[] = new Request[numberRequests];
        
        // Moves from old to new array (excluding one to be deleted)
        for (int i = 0; i < requestArr.length; i++) {
            if (i < pos) requestArrTemp[i] = requestArr[i];
            if (i > pos) requestArrTemp[i - 1] = requestArr[i];
        }
        
        // Saves the temporary array to the new array
        requestArr = requestArrTemp;
        numberRequests--;
        saveRequests();
    }
    
    // Deletes all of the Requests in the array & then saves it to the database
    public void resetRequests() {
        requestArr = new Request[0]; // Deletes all in the array
        numberRequests = 0; // Resets count of requests back to 0
        saveRequests(); // Saves changes to database
    }
    
    // Searches all Requests for the given query
    public Request [] searchRequests(String query) {
        // Creates temp array with max possible requests returned
        Request[] temp = new Request[numberRequests];
        int tempNumRequests = 0; // Counts no. of requests found
        
        // Searches for the data
        for (int i = 0; i < numberRequests; i++) {
            String data = requestArr[i].toString();
            // Checks if the query contains the forbidden char & return if so
            if (query.contains("^")) return new Request[0];
            if (data.contains(query)) {
                temp[tempNumRequests] = requestArr[i];
                tempNumRequests++;
            }
        }
        
        // Creates smaller array with just the number of requests found
        Request[] returnArr = new Request[tempNumRequests];
        // Moves to the new array
        System.arraycopy(temp, 0, returnArr, 0
                , tempNumRequests);
        return returnArr;
    }
    
    // Searches for the first ID that isn't used, this is to allow an easy way
    // to get an ID to use when creating a new Request
    public int findAvailableRequestID() {
        int availableID = 0; // Starts at lowest possible number
        // Checks if the current ID is being used, if so checks the next ID
        while (findRequestIDPos(availableID) != -1) {
            availableID++;
        }
        // After finds one that isn't used it returns it
        return availableID;
    }
    
    // Finds the position of the given requestID in the array
    private int findRequestIDPos(int ID) {
        /* Iterates through the array until it finds the ID. If it isn't found
           it returns -1 (an impossible position) to signal it wasn't found */
        for (int i = 0; i < numberRequests; i++) {
            int data = requestArr[i].getRequestID();
            if (data == ID) {
                return i;
            }
        }
        return -1;
    }
    
    // Checks if the given ISBN is already in the collection of books
    private boolean checkOwned(String ISBN) {
        // Variables
        String empty[] = new String[0];
        String fields[] = {"bookISBN"};
        
        // Searches for the ISBN
        String DB[][] = main.DatabaseManager.select("tblBooks"
                , fields, 0, false, empty, ""
                , empty, "WHERE BookISBN=" + ISBN);
        
        return DB.length > 0; // Returns whether it was found (> 0/true) or not
    }
    
    /* Checks if the given ISBN has already been requested and if so finds it's
       pos in the array */
    private int checkRequested(String ISBN) {
        // Variables
        int pos = -1;
        String empty[] = new String[0];
        String fields[] = {"RequestID", "RequestISBN"};
        
        // Searches for the ISBN
        String DB[][] = main.DatabaseManager.select("tblRequests"
                , fields, 0, false, empty, ""
                , empty, "WHERE RequestISBN=" + ISBN);
        
        if (DB.length == 1) { // Checks if the ISBN exists
            int ID = Integer.parseInt(DB[0][0]); // Saves the found ID
            pos = findRequestIDPos(ID); // Finds the position of said ID
        }
        
        return pos;
    }
    
    // Save the array to the database
    private void saveRequests() {
        // Deletes all current entries
        main.DatabaseManager.delete("tblRequests", "");
        
        /* Checks if there are any requests to save, if not returns from method
           Runs this check as otherwise will error out as it will try to get the
           data from entry 0 from an array with no entries */
        if (numberRequests == 0) return;
        
        // Saves each entry in the array
        for (int i = 0; i < numberRequests; i++) {
            
            // Creates an empty array to show that all columns will be entered
            String columns [] = new String [0];
            
            // Values to be inserted
            String values [] = new String [4];
            values[0] = "" + requestArr[i].getRequestID();
            values[1] = "" + requestArr[i].getISBN();
            values[2] = "" + requestArr[i].getRequestOwned();
            values[3] = "" + requestArr[i].getRequestAmount();
            
            // Inserts data into database
            main.DatabaseManager.insert("tblRequests", columns, values
                    , "");
        }
    }
}
