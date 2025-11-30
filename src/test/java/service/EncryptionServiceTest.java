package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Сервис для шифрования пароля")
class EncryptionServiceTest {

    @Test
    void testHashPassword() {
        String password = "testPassword123";
        String hashed = EncryptionService.hashPassword(password);

        assertNotNull(hashed);
        assertNotEquals(password, hashed);
        assertTrue(hashed.startsWith("$2a$"));
    }

    @Test
    void testCheckPassword() {
        String password = "testPassword123";
        String hashed = EncryptionService.hashPassword(password);

        assertTrue(EncryptionService.checkPassword(password, hashed));
        assertFalse(EncryptionService.checkPassword("wrongPassword", hashed));
    }

    @Test
    void testDifferentHashesForSamePassword() {
        String password = "samePassword";
        String hash1 = EncryptionService.hashPassword(password);
        String hash2 = EncryptionService.hashPassword(password);

        assertNotEquals(hash1, hash2); // Разные соли должны давать разные хеши
        assertTrue(EncryptionService.checkPassword(password, hash1));
        assertTrue(EncryptionService.checkPassword(password, hash2));
    }

    @Test
    void testCheckPasswordWithNull() {
        assertFalse(EncryptionService.checkPassword(null, "hash"));
        assertFalse(EncryptionService.checkPassword("password", null));
        assertFalse(EncryptionService.checkPassword(null, null));
    }
}