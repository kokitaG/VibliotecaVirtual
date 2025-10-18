package com.umg.Biblioteca_virtual.Repositories;

import com.umg.Biblioteca_virtual.entities.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {
    List<Libro> findByCategoria(String categoria);
    List<Libro> findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(String titulo, String autor);

    @Query("SELECT l FROM Libro l WHERE " +
            "LOWER(l.titulo) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR " +
            "LOWER(l.autor) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR " +
            "LOWER(l.isbn) LIKE LOWER(CONCAT('%', :busqueda, '%'))")
    List<Libro> buscarLibros(String busqueda);
}