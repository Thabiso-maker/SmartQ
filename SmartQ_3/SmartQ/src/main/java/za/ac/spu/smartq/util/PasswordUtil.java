package za.ac.spu.smartq.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Password hashing using salted SHA-256.
 *
 * NOTE: the design spec calls for bcrypt (via the jBCrypt library). This
 * project's build environment has no access to Maven Central to pull that
 * dependency, so this uses Java's built-in MessageDigest instead as a
 * dependency-free stand-in. If you can resolve Maven/Gradle dependencies
 * on your own machine, swap this out for jBCrypt (org.mindrot:jbcrypt) --
 * it's a drop-in replacement for hash()/verify() below.
 */
public class PasswordUtil {

    private static final SecureRandom RNG = new SecureRandom();

    public static String hash(String plainPassword) {
        byte[] salt = new byte[16];
        RNG.nextBytes(salt);
        byte[] hashed = sha256(salt, plainPassword);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hashed);
    }

    public static boolean verify(String plainPassword, String storedHash) {
        if (storedHash == null || !storedHash.contains(":")) return false;
        String[] parts = storedHash.split(":", 2);
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        byte[] actual = sha256(salt, plainPassword);
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] sha256(byte[] salt, String plainPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(plainPassword.getBytes("UTF-8"));
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }
}
