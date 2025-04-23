package it.polimi.ingsw.psp52.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    private User user;

    @BeforeEach
    void setUp() {
        user = new User(new UserCredentials("TestUser", "TestPassword"));
    }

    @Test
    void testPasswordHash() throws NoSuchAlgorithmException {
        String password = "TestPassword";
        assertEquals(generateHash(password), user.getCredentials().getPassword());
    }

    @Test
    void testChangePassword() throws NoSuchAlgorithmException {
        String oldPassword = "TestPassword";
        String newPassword = "NewPassword";

        // Test for correct change
        boolean result = user.getCredentials().changePassword(oldPassword, newPassword);
        assertTrue(result, "Password has changed");
        assertEquals(generateHash(newPassword), user.getCredentials().getPassword(), "New password is correct");

        // Test for wrong change
        result = user.getCredentials().changePassword(oldPassword, newPassword);
        assertFalse(result, "Password hasn't changed");
        assertEquals(generateHash(newPassword), user.getCredentials().getPassword(), "Still old password");
    }

    // Different method should give the same hash
    String generateHash(String string) throws NoSuchAlgorithmException {
        byte[] HEX_ARRAY = "0123456789abcdef".getBytes(StandardCharsets.US_ASCII);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(string.getBytes(StandardCharsets.UTF_8));
        byte[] hexChars = new byte[hash.length * 2];
        for (int i = 0; i < hash.length; i++) {
            int v = hash[i] & 0xFF;
            hexChars[i * 2] = HEX_ARRAY[v >>> 4];
            hexChars[i * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars, StandardCharsets.UTF_8);
    }

    @Test
    void testGetNickname() {
        assertEquals("TestUser", user.getCredentials().getNickname());
    }

    @Test
    void testSetNickname() {
        user.getCredentials().setNickname("NewNick");
        assertEquals("NewNick", user.getCredentials().getNickname());
    }

}