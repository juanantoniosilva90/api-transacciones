package com.transacciones.controller;

import com.transacciones.dto.TransaccionRequestDTO;
import com.transacciones.dto.TransaccionResponseDTO;
import com.transacciones.service.TransaccionPrimeraAPIService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transacciones/api")
public class TransaccionPrimeraAPIController {
    
    @Autowired
    private TransaccionPrimeraAPIService transaccionService;
    
    /**
     * Endpoint para procesar una transacción
     * Desencripta el secreto y envía a la segunda API
     */
    @PostMapping("/procesar")
    public ResponseEntity<?> procesarTransaccion(@Valid @RequestBody TransaccionRequestDTO request) {
        try {
            TransaccionResponseDTO response = transaccionService.procesarTransaccion(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ErrorResponse("Error al procesar transacción: " + e.getMessage())
            );
        }
    }
    
    /**
     * Endpoint de health check
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Primera API está funcionando");
    }
    
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ErrorResponse {
        private String mensaje;
    }
}
