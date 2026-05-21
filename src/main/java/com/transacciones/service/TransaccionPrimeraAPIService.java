package com.transacciones.service;

import com.transacciones.dto.TransaccionRequestDTO;
import com.transacciones.dto.TransaccionResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransaccionPrimeraAPIService {
    
    @Autowired
    private EncryptionService encryptionService;
    
    @Autowired
    private TransaccionFeignClient transaccionFeignClient;
    
    /**
     * Procesa una transacción: desencripta el secreto y envía a la segunda API
     */
    public TransaccionResponseDTO procesarTransaccion(TransaccionRequestDTO request) {
        try {
            // Desencriptar el secreto que viene desde el cliente
            String secretoDesencriptado = encryptionService.decrypt(request.getSecreto());
            
            // Actualizar el secreto en el DTO con el valor desencriptado
            request.setSecreto(secretoDesencriptado);
            
            // Enviar a la segunda API para guardar en base de datos
            TransaccionResponseDTO response = transaccionFeignClient.guardarTransaccion(request);
            
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Error al procesar transacción: " + e.getMessage(), e);
        }
    }
}
