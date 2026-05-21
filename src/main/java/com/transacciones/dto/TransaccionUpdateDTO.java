package com.transacciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransaccionUpdateDTO {
    
    @NotNull(message = "El id no puede ser nulo")
    private Long id;
    
    @NotBlank(message = "La referencia no puede estar vacía")
    private String referencia;
    
    @NotBlank(message = "El estatus no puede estar vacío")
    private String estatus;
}
