package com.transacciones.service;

import com.transacciones.entity.Auditoria;
import com.transacciones.repository.AuditoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Service
public class AuditoriaService {
    
    @Autowired
    private AuditoriaRepository auditoriaRepository;
    
    /**
     * Registra una acción de auditoría
     */
    public void registrarAuditoria(String usuario, String accion, String endpoint, String metodo,
                                   String detalles, String resultado, HttpServletRequest request,
                                   Long tiempoEjecucion) {
        Auditoria auditoria = new Auditoria();
        auditoria.setUsuario(usuario);
        auditoria.setAccion(accion);
        auditoria.setEndpoint(endpoint);
        auditoria.setMetodo(metodo);
        auditoria.setDetalles(detalles);
        auditoria.setResultado(resultado);
        auditoria.setFechaHora(LocalDateTime.now());
        auditoria.setDireccionIP(getClientIP(request));
        auditoria.setTiempoEjecucion(tiempoEjecucion);
        
        auditoriaRepository.save(auditoria);
    }
    
    /**
     * Obtiene la dirección IP del cliente
     */
    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0];
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
