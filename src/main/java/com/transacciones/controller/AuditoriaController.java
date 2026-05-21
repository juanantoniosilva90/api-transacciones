package com.transacciones.controller;

import com.transacciones.entity.Auditoria;
import com.transacciones.repository.AuditoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auditoria")
public class AuditoriaController {
    
    @Autowired
    private AuditoriaRepository auditoriaRepository;
    
    /**
     * Obtiene todos los registros de auditoría con paginación
     */
    @GetMapping
    public ResponseEntity<Page<Auditoria>> obtenerAuditoria(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fechaHora") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<Auditoria> auditoria = auditoriaRepository.findAll(pageable);
        return ResponseEntity.ok(auditoria);
    }
    
    /**
     * Obtiene registros de auditoría filtrados por usuario
     */
    @GetMapping("/usuario/{usuario}")
    public ResponseEntity<Page<Auditoria>> obtenerAuditoriaByUsuario(
            @PathVariable String usuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fechaHora"));
        Page<Auditoria> auditoria = auditoriaRepository.findByUsuario(usuario, pageable);
        return ResponseEntity.ok(auditoria);
    }
    
    /**
     * Obtiene registros de auditoría filtrados por acción
     */
    @GetMapping("/accion/{accion}")
    public ResponseEntity<Page<Auditoria>> obtenerAuditoriaByAccion(
            @PathVariable String accion,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fechaHora"));
        Page<Auditoria> auditoria = auditoriaRepository.findByAccion(accion, pageable);
        return ResponseEntity.ok(auditoria);
    }
}
