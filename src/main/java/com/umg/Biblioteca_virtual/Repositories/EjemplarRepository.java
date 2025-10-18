package com.umg.Biblioteca_virtual.Repositories;

import com.umg.Biblioteca_virtual.entities.Ejemplar;
import com.umg.Biblioteca_virtual.entities.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EjemplarRepository extends JpaRepository<Ejemplar, Long> {
    List<Ejemplar> findByLibro(Libro libro);
    List<Ejemplar> findByLibroAndEstado(Libro libro, String estado);
    Optional<Ejemplar> findByCodigoInterno(String codigoInterno);
    Long countByLibroAndEstado(Libro libro, String estado);
}