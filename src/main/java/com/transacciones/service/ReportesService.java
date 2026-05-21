package com.transacciones.service;

import com.transacciones.dto.EstadisticasDTO;
import com.transacciones.entity.Transaccion;
import com.transacciones.repository.TransaccionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ReportesService {
    
    @Autowired
    private TransaccionRepository transaccionRepository;
    
    /**
     * Genera estadísticas generales de transacciones
     */
    public EstadisticasDTO generarEstadisticas() {
        List<Transaccion> transacciones = transaccionRepository.findAll();
        
        EstadisticasDTO estadisticas = new EstadisticasDTO();
        
        // Total de transacciones
        estadisticas.setTotalTransacciones((long) transacciones.size());
        
        // Contar por estatus
        long aprobadas = transacciones.stream()
                .filter(t -> "Aprobada".equals(t.getEstatus()))
                .count();
        long canceladas = transacciones.stream()
                .filter(t -> "Cancelada".equals(t.getEstatus()))
                .count();
        
        estadisticas.setTransaccionesAprobadas(aprobadas);
        estadisticas.setTransaccionesCanceladas(canceladas);
        
        // Cálculos de importes
        if (!transacciones.isEmpty()) {
            BigDecimal importeTotal = transacciones.stream()
                    .map(Transaccion::getImporte)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal importePromedio = importeTotal.divide(
                    BigDecimal.valueOf(transacciones.size()),
                    2,
                    java.math.RoundingMode.HALF_UP
            );
            
            BigDecimal importeMaximo = transacciones.stream()
                    .map(Transaccion::getImporte)
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
            
            BigDecimal importeMinimo = transacciones.stream()
                    .map(Transaccion::getImporte)
                    .min(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
            
            estadisticas.setImporteTotal(importeTotal);
            estadisticas.setImportePromedio(importePromedio);
            estadisticas.setImporteMaximo(importeMaximo);
            estadisticas.setImporteMinimo(importeMinimo);
        } else {
            estadisticas.setImporteTotal(BigDecimal.ZERO);
            estadisticas.setImportePromedio(BigDecimal.ZERO);
            estadisticas.setImporteMaximo(BigDecimal.ZERO);
            estadisticas.setImporteMinimo(BigDecimal.ZERO);
        }
        
        return estadisticas;
    }
    
    /**
     * Genera estadísticas por operación
     */
    public java.util.Map<String, Long> generarEstadisticasPorOperacion() {
        List<Transaccion> transacciones = transaccionRepository.findAll();
        
        java.util.Map<String, Long> estadisticas = new java.util.HashMap<>();
        transacciones.forEach(t -> {
            String operacion = t.getOperacion();
            estadisticas.put(operacion, estadisticas.getOrDefault(operacion, 0L) + 1);
        });
        
        return estadisticas;
    }
    
    /**
     * Genera estadísticas por estatus
     */
    public java.util.Map<String, Long> generarEstadisticasPorEstatus() {
        List<Transaccion> transacciones = transaccionRepository.findAll();
        
        java.util.Map<String, Long> estadisticas = new java.util.HashMap<>();
        transacciones.forEach(t -> {
            String estatus = t.getEstatus();
            estadisticas.put(estatus, estadisticas.getOrDefault(estatus, 0L) + 1);
        });
        
        return estadisticas;
    }
}
