package obj;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class Request {
    // Variables
    private int requestID, requestAmount;
    private String ISBN;
    private boolean requestOwned;

    // Constructor
    public Request(int ID, String ISBN, int requestAmount, boolean requestOwned) {
        this.requestID = ID;
        this.ISBN = ISBN;
        this.requestAmount = requestAmount;
        this.requestOwned = requestOwned;
    }
    
    // Getters
    public int getRequestID() {
        return requestID;
    }

    public String getISBN() {
        return ISBN;
    }

    public int getRequestAmount() {
        return requestAmount;
    }

    public boolean getRequestOwned() {
        return requestOwned;
    }
    
    // Setters
    public void setRequestID(int requestID) {
        this.requestID = requestID;
    }

    public void setISBN(String ISBN) {
        this.ISBN = ISBN;
    }

    public void setRequestAmount(int requestAmount) {
        this.requestAmount = requestAmount;
    }

    public void setRequestOwned(boolean requestOwned) {
        this.requestOwned = requestOwned;
    }

    @Override
    public String toString() {
        if (requestOwned) {
            return requestID + "^" + ISBN + "^" + requestAmount + "^Owned";
        } else {
            return requestID + "^" + ISBN + "^" + requestAmount + "^Not";
        }
    }
    
    /* Increments the number of times the request has been requested by the 
       given amount */
    public void addRequestAmount(int addition) {
        requestAmount += addition;
    }
}
