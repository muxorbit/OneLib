package librarian;

import java.util.Scanner;
import static main.Utilities.requestManager;
import obj.Request;

/**
 *
 * @author Djkcool
 * OneLib
 * Back-end of the RequestsUI front-end class
 */

public class RequestBE {
    public static String getSelectedISBN(String selected) {
        // Makes sure the string isn't empty
        if (selected == null) return "";
        if (selected.isBlank()) return "";
        
        // Scans the selected given string (breaks it up into parts)
        Scanner sc = new Scanner(selected).useDelimiter(" - ");
        
        // Declares the ISBN var outside of the if so that it can be used later
        String ID = ""; 
        
        /* Checks if the ISBN is there, if it is it will get the ISBN from the 
           string, if not it will return that the ID wasn't found (blank) */
        if (sc.hasNext()) ID = sc.next(); 
        
        sc.close(); // Closes the scanner as it is no longer needed
        return ID; // Returns said ISBN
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
