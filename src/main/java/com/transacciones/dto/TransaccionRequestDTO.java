package com.transacciones.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransaccionRequestDTO {
    
    @NotBlank(message = "La operación no puede estar vacía")
    @Pattern(regexp = "^[a-zA-Z]+$", message = "La operación debe contener solo caracteres")
    private String operacion;
    
    @NotNull(message = "El importe no puede ser nulo")
    @DecimalMin(value = "0.01", message = "El importe debe ser mayor a 0")
    private BigDecimal importe;
    
    @NotBlank(message = "El cliente no puede estar vacío")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "El cliente debe contener solo caracteres")
    private String cliente;
    
    @NotBlank(message = "El secreto no puede estar vacío")
    private String secreto;
}
