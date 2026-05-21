package com.transacciones.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transacciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaccion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String operacion;
    
    @Column(nullable = false)
    private BigDecimal importe;
    
    @Column(nullable = false)
    private String cliente;
    
    @Column(nullable = false, unique = true)
    private String referencia;
    
    @Column(nullable = false)
    private String estatus;
    
    @Column(nullable = false)
    private String secreto;
    
    @Column(nullable = false)
    private LocalDateTime fechaCreacion;
    
    @Column
    private LocalDateTime fechaActualizacion;
}
