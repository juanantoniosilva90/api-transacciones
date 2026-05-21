package com.transacciones.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EncryptionServiceTest {

    private EncryptionService encryptionService;
    
    @BeforeEach
    void setUp() {
        encryptionService = new EncryptionService();
        // Configurar propiedades necesarias
        java.lang.reflect.Field field = null;
        try {
            field = EncryptionService.class.getDeclaredField("secretKey");
            field.setAccessible(true);
            field.set(encryptionService, "MySecureSecretKeyFor256BitAESEncryption!@#$%^&*()");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("No se pudo configurar la clave secreta");
        }
    }
    
    @Test
    void testEncryptDecrypt() {
        String original = "datosSecretos123";
        
        // Encriptar
        String encrypted = encryptionService.encrypt(original);
        assertNotNull(encrypted);
        assertNotEquals(original, encrypted);
        
        // Desencriptar
        String decrypted = encryptionService.decrypt(encrypted);
        assertEquals(original, decrypted);
    }
    
    @Test
    void testEncryptEmptyString() {
        String encrypted = encryptionService.encrypt("");
        assertNotNull(encrypted);
    }
    
    @Test
    void testDecryptInvalidData() {
        assertThrows(RuntimeException.class, () -> {
            encryptionService.decrypt("datosInvalidos");
        });
    }
}
