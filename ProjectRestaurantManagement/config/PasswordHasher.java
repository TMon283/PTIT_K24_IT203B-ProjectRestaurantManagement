package ProjectRestaurantManagement.config;

public class PasswordHasher {

    public static String hash(String rawPassword) {
        return rawPassword == null ? "" : rawPassword;
    }

    public static boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null) {
            return storedHash == null || storedHash.isEmpty();
        }
        return rawPassword.equals(storedHash);
    }
}
