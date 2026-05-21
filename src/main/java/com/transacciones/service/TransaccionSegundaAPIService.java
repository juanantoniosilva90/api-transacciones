package com.transacciones.service;

import com.transacciones.dto.TransaccionRequestDTO;
import com.transacciones.dto.TransaccionResponseDTO;
import com.transacciones.dto.TransaccionUpdateDTO;
import com.transacciones.entity.Transaccion;
import com.transacciones.repository.TransaccionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class TransaccionSegundaAPIService {
    
    @Autowired
    private TransaccionRepository transaccionRepository;
    
    /**
     * Guarda una transacción en la base de datos
     */
    public TransaccionResponseDTO guardarTransaccion(TransaccionRequestDTO request) {
        // Generar referencia aleatoria de 6 dígitos
        String referencia = generarReferencia();
        
        // Crear la entidad
        Transaccion transaccion = new Transaccion();
        transaccion.setOperacion(request.getOperacion());
        transaccion.setImporte(request.getImporte());
        transaccion.setCliente(request.getCliente());
        transaccion.setReferencia(referencia);
        transaccion.setEstatus("Aprobada");
        transaccion.setSecreto(request.getSecreto());
        transaccion.setFechaCreacion(LocalDateTime.now());
        
        // Guardar en la base de datos
        Transaccion guardada = transaccionRepository.save(transaccion);
        
        // Retornar el response
        return new TransaccionResponseDTO(
                guardada.getId(),
                guardada.getEstatus(),
                guardada.getReferencia(),
                guardada.getOperacion()
        );
    }
    
    /**
     * Genera una referencia aleatoria de 6 dígitos
     */
    private String generarReferencia() {
        Random random = new Random();
        int numero = 100000 + random.nextInt(900000);
        return String.valueOf(numero);
    }
    
    /**
     * Actualiza el estatus de una transacción
     */
    public TransaccionResponseDTO actualizarEstatus(TransaccionUpdateDTO updateDTO) {
        Optional<Transaccion> transaccionOpt = transaccionRepository.findById(updateDTO.getId());
        
        if (!transaccionOpt.isPresent()) {
            throw new RuntimeException("Transacción no encontrada");
        }
        
        Transaccion transaccion = transaccionOpt.get();
        
        // Validar que la referencia coincida
        if (!transaccion.getReferencia().equals(updateDTO.getReferencia())) {
            throw new RuntimeException("La referencia no coincide");
        }
        
        // Actualizar estatus
        if ("cancelar".equalsIgnoreCase(updateDTO.getEstatus())) {
            transaccion.setEstatus("Cancelada");
        } else {
            transaccion.setEstatus(updateDTO.getEstatus());
        }
        
        transaccion.setFechaActualizacion(LocalDateTime.now());
        Transaccion actualizada = transaccionRepository.save(transaccion);
        
        return new TransaccionResponseDTO(
                actualizada.getId(),
                actualizada.getEstatus(),
                actualizada.getReferencia(),
                actualizada.getOperacion()
        );
    }
    
    /**
     * Obtiene todas las transacciones con paginación
     */
    public Page<Transaccion> obtenerTransacciones(Pageable pageable) {
        return transaccionRepository.findAll(pageable);
    }
    
    /**
     * Obtiene una transacción por id
     */
    public Optional<Transaccion> obtenerTransaccionPorId(Long id) {
        return transaccionRepository.findById(id);
    }
}
