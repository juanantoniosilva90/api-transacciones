import CryptoJS from 'crypto-js'

const ENCRYPTION_KEY = '0123456789abcdef0123456789abcdef'

export const encryptionService = {
    /**
     * Encripta un texto usando AES-256
     */
    encrypt: (text) => {
        try {
            const encrypted = CryptoJS.AES.encrypt(text, ENCRYPTION_KEY).toString()
            return encrypted
        } catch (error) {
            console.error('Error al encriptar:', error)
            throw error
        }
    },
    
    /**
     * Desencripta un texto usando AES-256
     */
    decrypt: (encryptedText) => {
        try {
            const decrypted = CryptoJS.AES.decrypt(encryptedText, ENCRYPTION_KEY).toString(CryptoJS.enc.Utf8)
            return decrypted
        } catch (error) {
            console.error('Error al desencriptar:', error)
            throw error
        }
    }
}
