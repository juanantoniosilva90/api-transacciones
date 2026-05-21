package com.transacciones.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasDTO {
    private Long totalTransacciones;
    private Long transaccionesAprobadas;
    private Long transaccionesCanceladas;
    private BigDecimal importeTotal;
    private BigDecimal importePromedio;
    private BigDecimal importeMaximo;
    private BigDecimal importeMinimo;
}
