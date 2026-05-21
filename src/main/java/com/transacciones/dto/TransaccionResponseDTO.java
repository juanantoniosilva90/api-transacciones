package com.transacciones.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransaccionResponseDTO {
    private Long id;
    private String estatus;
    private String referencia;
    private String operacion;
}
