package librarian.backEnd;

import java.util.Scanner;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import static main.Utilities.isWholeNumber;
import static main.Utilities.requestManager;
import obj.BookManager;
import obj.Request;

/**
 *
 * @author Djkcool
 * OneLib
 * Back-end of the RequestsUI front-end class
 */

public class RequestBE {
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
            return "Invalid Selection";
        }
        
        // Gets the position in the array of the given ISBN
        int pos = requestManager.findRequestISBNPos(ISBNSelected);
        
        // Checks if the pos is a valid pos and if not returns that it isn't
        if (pos == -1) return "Invalid Selection";
        
        // Deletes the request with the given position in the array
        requestManager.removeRequest(pos);
        
        // Returns that the Request was deleted successfully
        return "Successful";
    }
    
    /* Gets the ISBN out of the given string */
    public static String getSelectedISBN(String selected) {
        // Makes sure the string isn't empty
        if (selected == null) return "";
        if (selected.isBlank()) return "";
        
        // Scans the selected given string (breaks it up into parts)
        Scanner sc = new Scanner(selected).useDelimiter(" - ");
        
        // Declares the ISBN var outside of the if so that it can be used later
        String ISBN = ""; 
        
        /* Checks if the ISBN is there, if it is it will get the ISBN from the 
           string, if not it will return that the ISBN wasn't found (blank) */
        if (sc.hasNext()) ISBN = sc.next(); 
        
        sc.close(); // Closes the scanner as it is no longer needed
        return ISBN; // Returns said ISBN
    }
    
    public static String [] searchRequests(String query) {
        // Searches for query and loads into array
        Request booksFound [] = requestManager.searchRequests(query);
        
        // Prepares array for the string data to be loaded into
        String requestList [] = new String[booksFound.length];
        
        /* Iterates through all the books that were found, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < requestList.length; i++) {
            Request currRequest = booksFound[i];
            requestList[i] = buildRequestListEntry(currRequest);
        }
        
        /* If there are no Requests it will change the array so that it will 
           display to the user that there are no Requests */
        if (requestList.length == 0) {
            requestList = new String [1];
            requestList[0] = "No requests";
        }
        
        return requestList; // Returns the list of Requests found
    }
    
    /* Gets all the Requests and their data and puts it in a string array so 
       that it can be used to display a list of all the Requests to the user */
    public static String [] updateRequestList() {
        String requestList[] = new String [requestManager.getNumberRequests()];
        
        /* Iterates through all the requests in the database, gets their data &
           formats it then puts it in the array to be returned */
        for (int i = 0; i < requestList.length; i++) {
            Request currRequest = requestManager.getRequest(i);
            requestList[i] = buildRequestListEntry(currRequest);
        }
        
        /* If there are no requests it will change the array so that it will 
           display to the user that there are no requests */
        if (requestList.length == 0) {
            requestList = new String [1];
            requestList[0] = "No requests";
        }
        
        return requestList; // Returns the list of requests
    }
    
    /* Gets the data from the given Request and formats it into a readable 
       string that will be used in the list of requests displayed to the user */
    private static String buildRequestListEntry(Request currRequest) {
        // Gets the data from the Request and stores it
        String ISBN = currRequest.getISBN();
        int requestAmount = currRequest.getRequestAmount();
        
        // Converts the data into a readable string format
        String requestListEntry = ISBN + " - " + requestAmount + " - ";
        
        /* Convertes the true/false for whether a Request is owned to Owned/Not
           Owned and adds it to the readable string*/
        if (currRequest.getRequestOwned()) requestListEntry += "Owned";
        else requestListEntry += "Not Owned";
        
        // Returns the readable string
        return requestListEntry;
    }
}
