package com.umg.Biblioteca_virtual.services;

import com.umg.Biblioteca_virtual.entities.Libro;
import com.umg.Biblioteca_virtual.entities.Ejemplar;
import com.umg.Biblioteca_virtual.Repositories.LibroRepository;
import com.umg.Biblioteca_virtual.Repositories.EjemplarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class LibroService {
    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private EjemplarRepository ejemplarRepository;

    public List<Libro> listarTodos() {
        return libroRepository.findAll();
    }

    public Optional<Libro> buscarPorId(Long id) {
        return libroRepository.findById(id);
    }

    public List<Libro> buscar(String busqueda) {
        return libroRepository.buscarLibros(busqueda);
    }

    @Transactional
    public Libro guardar(Libro libro) {
        return libroRepository.save(libro);
    }

    @Transactional
    public void eliminar(Long id) {
        libroRepository.deleteById(id);
    }

    public Long contarDisponibles(Long idLibro) {
        Libro libro = libroRepository.findById(idLibro).orElse(null);
        if (libro == null) return 0L;
        return ejemplarRepository.countByLibroAndEstado(libro, "disponible");
    }

    public List<Ejemplar> obtenerEjemplares(Long idLibro) {
        Libro libro = libroRepository.findById(idLibro).orElse(null);
        if (libro == null) return List.of();
        return ejemplarRepository.findByLibro(libro);
    }
}