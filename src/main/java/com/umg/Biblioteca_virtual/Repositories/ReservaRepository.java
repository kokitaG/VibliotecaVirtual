package com.umg.Biblioteca_virtual.Repositories;

import com.umg.Biblioteca_virtual.entities.Reserva;
import com.umg.Biblioteca_virtual.entities.Usuario;
import com.umg.Biblioteca_virtual.entities.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByUsuario(Usuario usuario);
    List<Reserva> findByLibroAndEstadoOrderByPrioridadAscFechaReservaAsc(Libro libro, String estado);
    List<Reserva> findByEstado(String estado);

    @Query("SELECT r FROM Reserva r WHERE r.estado = 'activa' AND r.fechaExpiracion < :fecha")
    List<Reserva> findReservasExpiradas(LocalDateTime fecha);

    Long countByEstado(String estado);
}
