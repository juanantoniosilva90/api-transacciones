package com.transacciones.config;

import com.transacciones.service.AuditoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuditoriaInterceptor implements HandlerInterceptor {
    
    @Autowired
    private AuditoriaService auditoriaService;
    
    private static final ThreadLocal<Long> startTime = new ThreadLocal<>();
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) 
            throws Exception {
        startTime.set(System.currentTimeMillis());
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, 
                               Exception ex) throws Exception {
        try {
            long tiempoEjecucion = System.currentTimeMillis() - startTime.get();
            
            // Ignorar requests públicos
            if (request.getServletPath().startsWith("/api/auth") || 
                request.getServletPath().contains("/h2-console") ||
                request.getServletPath().contains("/swagger")) {
                return;
            }
            
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String usuario = auth != null ? auth.getName() : "ANONIMO";
            
            String accion = determinarAccion(request.getMethod(), request.getServletPath());
            String resultado = response.getStatus() < 400 ? "EXITOSO" : "FALLIDO";
            
            auditoriaService.registrarAuditoria(
                usuario,
                accion,
                request.getServletPath(),
                request.getMethod(),
                null,
                resultado,
                request,
                tiempoEjecucion
            );
        } finally {
            startTime.remove();
        }
    }
    
    private String determinarAccion(String metodo, String path) {
        if (path.contains("/transacciones/api/procesar")) {
            return "PROCESAR_TRANSACCION";
        } else if (path.contains("/transacciones") && "GET".equals(metodo)) {
            return "CONSULTAR_TRANSACCIONES";
        } else if (path.contains("/transacciones") && "PATCH".equals(metodo)) {
            return "ACTUALIZAR_TRANSACCION";
        }
        return metodo + "_" + path;
    }
}
