package com.transacciones.controller;

import com.transacciones.dto.TransaccionRequestDTO;
import com.transacciones.dto.TransaccionResponseDTO;
import com.transacciones.dto.TransaccionUpdateDTO;
import com.transacciones.entity.Transaccion;
import com.transacciones.service.TransaccionSegundaAPIService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transacciones")
public class TransaccionSegundaAPIController {
    
    @Autowired
    private TransaccionSegundaAPIService transaccionService;
    
    /**
     * Endpoint para guardar una transacción (llamado desde Primera API)
     */
    @PostMapping("/guardar")
    public ResponseEntity<TransaccionResponseDTO> guardarTransaccion(@Valid @RequestBody TransaccionRequestDTO request) {
        try {
            TransaccionResponseDTO response = transaccionService.guardarTransaccion(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Endpoint para actualizar estatus de una transacción (PATCH)
     */
    @PatchMapping("/actualizar")
    public ResponseEntity<TransaccionResponseDTO> actualizarEstatus(
            @RequestParam Long id,
            @RequestParam String referencia,
            @RequestParam String estatus) {
        try {
            TransaccionUpdateDTO updateDTO = new TransaccionUpdateDTO(id, referencia, estatus);
            TransaccionResponseDTO response = transaccionService.actualizarEstatus(updateDTO);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Endpoint para obtener todas las transacciones con paginación
     */
    @GetMapping
    public ResponseEntity<Page<Transaccion>> obtenerTransacciones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<Transaccion> transacciones = transaccionService.obtenerTransacciones(pageable);
        return ResponseEntity.ok(transacciones);
    }
    
    /**
     * Endpoint para obtener una transacción por id
     */
    @GetMapping("/{id}")
    public ResponseEntity<Transaccion> obtenerTransaccionPorId(@PathVariable Long id) {
        return transaccionService.obtenerTransaccionPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Endpoint de health check
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Segunda API está funcionando");
    }
}
