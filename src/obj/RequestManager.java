package obj;

import java.util.ArrayList;
import java.util.Arrays;
import static main.Utilities.bookManager;

/**
 *
 * @author muxorbit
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
        ArrayList<ArrayList<String>> DB = main.DatabaseManager.select(
                "tblRequests", empty, 0, false, empty
                , "", empty, "");
        
        // Prepares variables to store data from database
        requestArr = new Request [DB.size()];
        numberRequests = 0;
        
        // Saves each row in the table into a new Request in requestArr
        for (int i = 0; i < DB.size(); i++) {
            int requestID = Integer.parseInt(DB.get(i).get(0));
            String ISBN = DB.get(i).get(1);
            boolean owned = Boolean.parseBoolean(DB.get(i).get(2));
            int requestAmount = Integer.parseInt(DB.get(i).get(3));
            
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
        if (!BookManager.ISBNChecker(ISBN)) return "Invalid; ISBN";
        
        /* Checks if the Request has already been requested, if so increments 
           the request amount of that request */
        if (findRequestISBNPos(ISBN) != -1) {
            requestArr[findRequestISBNPos(ISBN)].addRequestAmount(
                    requestAmount);
            saveRequests();
            return "Successful";
        }
        
        // If the ID already exists it doesn't add it
        if (findRequestIDPos(ID) != -1) return "Invalid; Request ID";
        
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
    
    // Updates the request at the given pos with the given data (checks first) 
    public String editRequest(int pos, String ISBN, int requestAmount) {
        String returnStr = "No updates";
        /* Checks if the given ISBN is a valid ISBN, if not returns that it 
           isn't valid */
        if (!BookManager.ISBNChecker(ISBN)) return "Invalid; ISBN";
        
        /* Checks if the given ISNB is not used in another request */
        if (findRequestISBNPos(ISBN) != -1 && findRequestISBNPos(ISBN) != pos) {
            return "Invalid; ISBN";
        }
        
        /* Checks if the given position is a valid position in the array, if not
           returns that it isn't a valid position in the array and therefore an
           invalid selection */
        if (pos < 0 || pos >= numberRequests) {
            return "Invalid; The selection in the table";
        }
        
        /* Checks if the request amount is a valid amount, if not returns that
           it isn't */
        if (requestAmount < 1) return "Invalid; Request amount";
        
        /* Checks if the ISBN has been edited and if so will update the Request
           at the given position in the array's ISBN, and update the return
           string so that it will tell the user that the operation was done 
           successfully */
        if (!requestArr[pos].getISBN().equals(ISBN)) {
            requestArr[pos].setISBN(ISBN);
            returnStr = "Successful";
        }
        
        /* Checks if the amount of requests has been edited and if so will 
           update the Request at the given pos's amount of requests, and update
           the return string so that it will tell the user that the operation 
           was done successfully */
        if (requestArr[pos].getRequestAmount() != requestAmount) {
            requestArr[pos].setRequestAmount(requestAmount);
            returnStr = "Successful";
        }
        
        saveRequests(); // Saves the changes to the database
        
        /* Returns whether any things was updated or not, if something was 
           updated it will display to the user that the operation was done 
           successfully */
        return returnStr;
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
            else if (i > pos) requestArrTemp[i - 1] = requestArr[i];
        }
        
        // Saves the temporary array to the new array
        requestArr = requestArrTemp;
        saveRequests();
    }
    
    // Deletes all of the Requests in the array & then saves it to the database
    public void resetRequests() {
        requestArr = new Request[0]; // Deletes all in the array
        numberRequests = 0; // Resets count of requests back to 0
        saveRequests(); // Saves changes to database
    }
    
    /* Checks if there is a request with the given ISBN and if there is then it
       sets whether it is owned or not to the given ownership status and saves 
       the changes to the database*/
    public void updateOwnership(String ISBN, boolean ownershipStatus) {
        /* Checks if there is an request with the given ISBN, if not returns
           from method */
        int pos = findRequestISBNPos(ISBN);
        if (pos == -1) return;
        
        // Sets the requests ownership status
        requestArr[pos].setRequestOwned(ownershipStatus);
        saveRequests(); // Saves the changes to the database
    }
    
    // Searches all Requests for the given query
    public Request [] searchRequests(String query) {
        // Checks if the query contains the forbidden char & return if so
        if (query.contains("^")) return new Request[0];
        
        /* Creates temp array with max possible requests returned to store
           the Requests found */
        Request[] temp = new Request[numberRequests];
        int tempNumRequests = 0; // Counts no. of requests found
        
        /* Searches for the data by iterating through each Request in the array
           and then checking if that Request contains the query and if so adds
           it to the array of request found */
        for (Request request : requestArr) {
            // Changes it so that it is case insensitive
            String data = request.toString().toLowerCase();
            
            /* Checks if data has the query and if so adds the current Request
               to the array of Requests found */
            if (data.contains(query.toLowerCase())) {
                temp[tempNumRequests] = request;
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
    
    // Find the pos of the given ISBN in requestArr; -1 means not found
    public int findRequestISBNPos(String ISBN) {
        // Makes sure that ISBN isn't empty
        if (ISBN == null) return -1;
        if (ISBN.isBlank()) return -1;
        
        // Checks whether a Request has used it (Iterates through each Request)
        for (int i = 0; i < numberRequests; i++) {
            // Gets current Request's ISBN to compare
            String data = requestArr[i].getISBN();
            
            /* Checks if it equals to the given ISBN and if so returns this 
               Request's position */
            if (data.equalsIgnoreCase(ISBN)) {
                return i;
            }
        }
        
        // If no Requests were found with the matching ISBN returns -1
        return -1;
    }
    
    /* Searches for the first ID that isn't used, this is to allow an easy way
       to get an ID to use when creating a new Request */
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
        /* Trys to get the position of the given ISBN, if it is not in the
           collection of books it will return -1 and therefore returns whether
           that position is not equal to -1 (will be owned and therefore will 
           return true, otherwise returns false) */
        return bookManager.findBookISBNPos(ISBN) != -1;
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
            values[1] = requestArr[i].getISBN();
            values[2] = "" + requestArr[i].getRequestOwned();
            values[3] = "" + requestArr[i].getRequestAmount();
            
            String valueTypes [] = {"int", "String", "boolean", "int"};
            
            // Inserts data into database
            main.DatabaseManager.insert("tblRequests", columns, values
                    , valueTypes, "");
        }
    }
}
