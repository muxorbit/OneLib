package obj;

/**
 *
 * @author Djkcool
 * OneLib
 */

public class Request {
    // Variables
    private int requestID, ISBN, requestAmount;
    private boolean requestOwned;

    // Constructor
    public Request(int ID, int ISBN, int requestAmount, boolean requestOwned) {
        this.requestID = ID;
        this.ISBN = ISBN;
        this.requestAmount = requestAmount;
        this.requestOwned = requestOwned;
    }
    
    // Getters
    public int getRequestID() {
        return requestID;
    }

    public int getISBN() {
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

    public void setISBN(int ISBN) {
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
        return "Request:\nrequestID= " + requestID + "\nISBN= " + ISBN 
                + "\nrequestAmount= " + requestAmount + "\nrequestOwned= "
                + requestOwned;
    }
    
}
