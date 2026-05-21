package com.transacciones.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Auditoria {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String usuario;
    
    @Column(nullable = false)
    private String accion;
    
    @Column(nullable = false)
    private String endpoint;
    
    @Column(nullable = false)
    private String metodo;
    
    @Column(columnDefinition = "LONGTEXT")
    private String detalles;
    
    @Column(nullable = false)
    private String resultado;
    
    @Column(nullable = false)
    private LocalDateTime fechaHora;
    
    @Column
    private String direccionIP;
    
    @Column
    private Long tiempoEjecucion;
}
