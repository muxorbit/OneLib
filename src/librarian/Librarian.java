package librarian;

/**
 *
 * @author Djkcool=
 * OneLib
 */

public class Librarian {
    // Variables
    private int librarianID;
    private String username, password;

    // Constructor
    public Librarian(int ID, String uname, String pword) {
        this.librarianID = ID;
        this.username = uname;
        this.password = pword;
    }

    // Getters
    public int getLibrarianID() {
        return librarianID;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    // Setters
    public void setLibrarianID(int ID) {
        int oldLibrarianID = this.librarianID;
        this.librarianID = ID;;
        String changes[] = new String[1];
        changes[0] = "LibrarianID=\"" + ID + "\"";
        String conditions = "WHERE LibrarianID=" + oldLibrarianID;
        main.DatabaseManager.update("tblLibrarians", changes,
                conditions);
    }

    public void setUsername(String uname) {
        this.username = uname;
        String changes[] = new String[1];
        changes[0] = "LibrarianUsername=\"" + uname + "\"";
        String conditions = "WHERE LibrarianID=" + librarianID;
        main.DatabaseManager.update("tblLibrarians", changes,
                conditions);
    }

    // Outputs all the variables excluding the password variable for security
    // reasons
    @Override
    public String toString() {
        return librarianID + "^" + username;
    }
    
    /* Method to do this here as password is a private field and therefore can't
       be checked from outside this class and will need a method to start the
       check in the class */
    public boolean checkPassword(String given) {
        return main.Hasher.verifyString(given, password);
    }
    
    // Updates the user's password to the given password if the given old 
    // password is correct
    public String updatePassword(String old, String updated) {
        // Makes sure the given password is the correct password
        if (checkPassword(old) != true) return "Incorrect"; 
        else {
            // Generates a new hash for the updated password
            password = main.Hasher.hashString(updated);
            
            String changes[] = new String[1];
            changes[0] = "LibrarianPassword=\"" + password + "\"";
            String conditions = "WHERE LibrarianID=" + librarianID;
            main.DatabaseManager.update("tblLibrarians", changes,
                    conditions);
            return "Password updated";
        }
    }
}
