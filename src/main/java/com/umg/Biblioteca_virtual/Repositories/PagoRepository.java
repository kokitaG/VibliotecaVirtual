package com.umg.Biblioteca_virtual.Repositories;

import com.umg.Biblioteca_virtual.entities.Pago;
import com.umg.Biblioteca_virtual.entities.Usuario;
import com.umg.Biblioteca_virtual.entities.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByUsuario(Usuario usuario);
    List<Pago> findByPrestamo(Prestamo prestamo);
}