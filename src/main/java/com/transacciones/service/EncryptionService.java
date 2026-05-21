package com.transacciones.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
public class EncryptionService {
    
    @Value("${encryption.secret-key}")
    private String secretKey;
    
    private static final String ALGORITHM = "AES";
    
    /**
     * Desencripta un texto cifrado con AES-256
     */
    public String decrypt(String encryptedData) {
        try {
            byte[] decodedKey = Base64.getDecoder().decode(getEncodedKey());
            SecretKeySpec originalKey = new SecretKeySpec(decodedKey, 0, decodedKey.length, ALGORITHM);
            
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, originalKey);
            
            byte[] decodedData = Base64.getDecoder().decode(encryptedData);
            byte[] decryptedData = cipher.doFinal(decodedData);
            
            return new String(decryptedData);
        } catch (Exception e) {
            throw new RuntimeException("Error al desencriptar datos: " + e.getMessage(), e);
        }
    }
    
    /**
     * Encripta un texto con AES-256
     */
    public String encrypt(String data) {
        try {
            byte[] decodedKey = Base64.getDecoder().decode(getEncodedKey());
            SecretKeySpec originalKey = new SecretKeySpec(decodedKey, 0, decodedKey.length, ALGORITHM);
            
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, originalKey);
            
            byte[] encryptedData = cipher.doFinal(data.getBytes());
            
            return Base64.getEncoder().encodeToString(encryptedData);
        } catch (Exception e) {
            throw new RuntimeException("Error al encriptar datos: " + e.getMessage(), e);
        }
    }
    
    /**
     * Genera una clave codificada en Base64 de 32 bytes para AES-256
     */
    private String getEncodedKey() {
        byte[] key = secretKey.getBytes();
        byte[] hash = new byte[32];
        System.arraycopy(key, 0, hash, 0, Math.min(key.length, hash.length));
        return Base64.getEncoder().encodeToString(hash);
    }
}
