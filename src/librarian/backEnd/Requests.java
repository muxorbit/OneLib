package librarian.backEnd;

import javax.swing.JSpinner;
import javax.swing.JTextField;
import static main.Utilities.isWholeNumber;
import static main.Utilities.requestManager;
import obj.BookManager;
import obj.Request;

/**
 *
 * @author muxorbit
 * OneLib
 * Back-end of the RequestsUI front-end class
 */

public class Requests {
    /* Adds a Request with the given information and saves it to the database of
       Requests after running some conversions and checks on the given data */
    public static String addRequest(JTextField ISBNField
            , JSpinner requestAmountField) {
        // Converts the ISBN field to text
        String ISBN = ISBNField.getText();
        
        /* Converts requestAmount spinner to an object to check whether it had a
           value, if not returns that there was something wrong with it, if has 
           a value convert it to a string to check if it is a number */
        Object requestAmountObj = requestAmountField.getValue();
        if (requestAmountObj == null) return "RequestAmount";
        String requestAmountStr = requestAmountObj.toString();
        
        /* Checks if requestAmount is a valid number, if not returns that there 
           is something wrong with it, if is valid converts it to an integer */
        if (!isWholeNumber(requestAmountStr)) return "RequestAmount";
        int requestAmount = Integer.parseInt(requestAmountStr);
        
        /* Removes all of the '-''s in the ISBN for easier storage & better 
           consistency */
        ISBN = ISBN.replace("-", "");
        
        /* Adds the Request to the database and returns the message the method
           that adds it returns */
        return requestManager.addRequest(
                requestManager.findAvailableRequestID(), ISBN
                , requestAmount);
    }
    
    // Updates the Request with the given position with the given information
    public static String editRequest(int pos, JTextField ISBNField
            , JSpinner requestAmountField) {
        // Converts the ISBN field to text
        String ISBN = ISBNField.getText();
        
        /* Converts requestAmount spinner to an object to check whether it had a
           value, if not returns that there was something wrong with it, if has 
           a value convert it to a string to check if it is a number */
        Object requestAmountObj = requestAmountField.getValue();
        if (requestAmountObj == null) return "RequestAmount";
        String requestAmountStr = requestAmountObj.toString();
        
        /* Checks if requestAmount is a valid number, if not returns that there 
           is something wrong with it, if is valid converts it to an integer */
        if (!isWholeNumber(requestAmountStr)) return "RequestAmount";
        int requestAmount = Integer.parseInt(requestAmountStr);
        
        /* Removes all of the '-''s in the ISBN for easier storage & better 
           consistency */
        ISBN = ISBN.replace("-", "");
        
        // Runs the method to edit the request and returns anything it sends
        return requestManager.editRequest(pos, ISBN, requestAmount);
    }
    
    // Runs some checks, if passed deletes the Request with the given ISBN
    public static String deleteRequest(String ISBNSelected) {
        /* Checks if the given ISBN is a valid ISBN, if not returns that it 
           isn't valid */
        if (!BookManager.ISBNChecker(ISBNSelected)) {
            return "Invalid; The selection in the table";
        }
        
        // Gets the position in the array of the given ISBN
        int pos = requestManager.findRequestISBNPos(ISBNSelected);
        
        // Checks if the pos is a valid pos and if not returns that it isn't
        if (pos == -1) return "Invalid; The selection in the table";
        
        // Deletes the request with the given position in the array
        requestManager.removeRequest(pos);
        
        // Returns that the Request was deleted successfully
        return "Successful";
    }
    
    /* Searches for the given query in all of the Requests, formats the Requests
       that were found into a 2D string array that can be displayed as a table
       to the user */
    public static String [][] searchRequests(String query) {
        // Searches for query and loads into array
        Request booksFound [] = requestManager.searchRequests(query);
        
        // Prepares array for the string arrays data to be loaded into
        String requestList [][] = new String[booksFound.length][3];
        
        /* Iterates through all the Requests that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < requestList.length; i++) {
            Request currRequest = booksFound[i];
            requestList[i] = buildRequestTableEntry(currRequest);
        }
        
        return requestList; // Returns the table of Requests found
    }
    
    /* Gets all the Requests and their data in string arrays and puts those 
       arrays in a 2D string array so that it can be used to display a table of 
       all the Requests to the user */
    public static String [][] updateRequestTable() {
        /* Prepares a 2D array of the required length to store the data for the
           table (will be returned) */
        String requestList[][] = new String 
                [requestManager.getNumberRequests()][3];
        
        /* Iterates through all the requests in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < requestList.length; i++) {
            Request currRequest = requestManager.getRequest(i);
            requestList[i] = buildRequestTableEntry(currRequest);
        }
        
        return requestList; // Returns the table of requests
    }
    
    /* Gets the data from the given Request and formats it into a string array 
       that will be used as a row in the table of requests displayed to the user
    */
    private static String [] buildRequestTableEntry(Request currRequest) {
        /* Prepares a string array that will contain the data from the request
           that will be displayed to the user */
        String [] requestTableEntry = new String[3];
        
        // Gets the data from the Request and stores it
        requestTableEntry[0] = currRequest.getISBN();
        requestTableEntry[1] = "" + currRequest.getRequestAmount();
        
        /* Convertes the true/false for whether a Request is owned to Owned/Not
           Owned and adds it to the string array */
        if (currRequest.getRequestOwned()) requestTableEntry[2] = "Owned";
        else requestTableEntry[2] = "Not Owned";
        
        return requestTableEntry; // Returns the string array
    }
}
