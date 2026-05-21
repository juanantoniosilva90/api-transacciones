package com.transacciones.repository;

import com.transacciones.entity.Auditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    Page<Auditoria> findByUsuario(String usuario, Pageable pageable);
    Page<Auditoria> findByAccion(String accion, Pageable pageable);
    List<Auditoria> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);
    Page<Auditoria> findAll(Pageable pageable);
}
