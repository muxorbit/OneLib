package main;

import java.io.File;
import java.io.IOException;
import net.ucanaccess.jdbc.JackcessOpenerInterface;
import com.healthmarketscience.jackcess.crypt.CryptCodecProvider;
import com.healthmarketscience.jackcess.Database;
import com.healthmarketscience.jackcess.DatabaseBuilder;

/**
 *
 * @author muxorbit
 * OneLib
 */

public class CryptCodecOpener implements JackcessOpenerInterface   {

    // Opens the encrypted database using the Jackcess encrypted library
    // Used by UCanAccess to access the encrypted database
    @Override
    public Database open(File fl, String pwd) throws IOException {
        // Creates a new database maker
        DatabaseBuilder dbd = new DatabaseBuilder(fl);
        
        // Sets its properties
        dbd.setAutoSync(false);
        // One below allow the ability to open the encrypted database
        dbd.setCodecProvider(new CryptCodecProvider(pwd));
        dbd.setReadOnly(false);
        
        // Opens the database and returns it
        return dbd.open();

    }
}
