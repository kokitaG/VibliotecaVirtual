package com.umg.Biblioteca_virtual.Repositories;

import com.umg.Biblioteca_virtual.entities.Prestamo;
import com.umg.Biblioteca_virtual.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    List<Prestamo> findByUsuario(Usuario usuario);
    List<Prestamo> findByEstado(String estado);
    List<Prestamo> findByUsuarioAndEstado(Usuario usuario, String estado);

    @Query("SELECT p FROM Prestamo p WHERE p.estado = 'activo' AND p.fechaVencimiento < :fecha")
    List<Prestamo> findPrestamosVencidos(LocalDateTime fecha);

    @Query("SELECT p FROM Prestamo p WHERE p.estado = 'activo' " +
            "AND p.fechaVencimiento BETWEEN :fechaInicio AND :fechaFin")
    List<Prestamo> findPrestamosPorVencer(LocalDateTime fechaInicio, LocalDateTime fechaFin);

    Long countByEstado(String estado);

    /**
     * Busca préstamos por ID de préstamo, nombre del usuario, o título del libro.
     * Se removió la referencia a 'p.usuario.apellido' porque causaba 'UnknownPathException'
     * (el campo no existe en la entidad Usuario).
     */
    @Query("SELECT p FROM Prestamo p WHERE " +
            "CAST(p.idPrestamo AS string) LIKE %:termino% OR " +
            "LOWER(p.usuario.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            "LOWER(p.ejemplar.libro.titulo) LIKE LOWER(CONCAT('%', :termino, '%'))")
    List<Prestamo> buscarPrestamos(@Param("termino") String termino);
}
