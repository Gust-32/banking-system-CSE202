package bw.bank.model;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserCredentials {
    public static final String TELLER = "TELLER";
    public static final String CUSTOMER = "CUSTOMER";

    private final String username;
    private final String role;
    private final String customerId;     // null for tellers
    private final String salt;           // Base64
    private final String passwordHash;   // Base64

    // used when loading from the database
    public UserCredentials(String username, String role, String customerId,
                           String salt, String passwordHash) {
        this.username = username;
        this.role = role;
        this.customerId = customerId;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    // used when creating a new login: generates a random salt and hashes the password
    public static UserCredentials create(String username, String password,
                                         String role, String customerId) {
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        return new UserCredentials(username, role, customerId,
                Base64.getEncoder().encodeToString(saltBytes), hash(password, saltBytes));
    }

    public boolean verify(String password) {
        if (password == null) return false;
        byte[] saltBytes = Base64.getDecoder().decode(salt);
        return MessageDigest.isEqual(hash(password, saltBytes).getBytes(), passwordHash.getBytes());
    }

    private static String hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
            byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(h);
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }

    public boolean isTeller() { return TELLER.equals(role); }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getCustomerId() { return customerId; }
    public String getSalt() { return salt; }
    public String getPasswordHash() { return passwordHash; }
}
