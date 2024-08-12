package main;

import com.password4j.Argon2Function;
import com.password4j.Hash;
import com.password4j.Password;
import com.password4j.types.Argon2;

/**
 *
 * @author Djkcool
 * OneLib
 * This is a separate class because it is used with members and librarians so to
 * avoid duplication
 */

public class Hasher {

    // Hashes a given string into a 128-bit long Argon2id hash with the salt
    // built in using the password4j library
    public static String hashPassword(String given) {
        // Sets the configuration for the argon hasher; Memory=16MB,
        // Iterations=40, Parallelism/Threads=1, Output Length=128 bits, using
        // v19 of Argon2id
        Argon2Function argon = Argon2Function.getInstance(16, 40,
                1, 128, Argon2.ID, 19);
        // Generates the hash of the given string with a random 64 bit salt and
        // the previous argon configuration
        Hash hash = Password.hash(given).addRandomSalt(64)
                .with(argon);
        // Returns the 128-bit hashed string
        return hash.getResult();
    }
    
}
