package com.transacciones.controller;

import com.transacciones.dto.EstadisticasDTO;
import com.transacciones.service.ReportesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/reportes")
public class ReportesController {
    
    @Autowired
    private ReportesService reportesService;
    
    /**
     * Obtiene estadísticas generales
     */
    @GetMapping("/estadisticas")
    public ResponseEntity<EstadisticasDTO> obtenerEstadisticas() {
        EstadisticasDTO estadisticas = reportesService.generarEstadisticas();
        return ResponseEntity.ok(estadisticas);
    }
    
    /**
     * Obtiene estadísticas por operación
     */
    @GetMapping("/por-operacion")
    public ResponseEntity<Map<String, Long>> obtenerEstadisticasPorOperacion() {
        Map<String, Long> estadisticas = reportesService.generarEstadisticasPorOperacion();
        return ResponseEntity.ok(estadisticas);
    }
    
    /**
     * Obtiene estadísticas por estatus
     */
    @GetMapping("/por-estatus")
    public ResponseEntity<Map<String, Long>> obtenerEstadisticasPorEstatus() {
        Map<String, Long> estadisticas = reportesService.generarEstadisticasPorEstatus();
        return ResponseEntity.ok(estadisticas);
    }
}
