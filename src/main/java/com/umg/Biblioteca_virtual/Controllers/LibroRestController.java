// LibroRestController.java
package com.umg.Biblioteca_virtual.Controllers;

import com.umg.Biblioteca_virtual.entities.Libro;
import com.umg.Biblioteca_virtual.services.LibroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/libros")
@CrossOrigin(origins = "*")
public class LibroRestController {

    @Autowired
    private LibroService libroService;

    // =================================================================
    // MÉTODO UNIFICADO PARA LISTAR Y BUSCAR
    // GET /api/libros            -> Retorna todos los libros
    // GET /api/libros?keyword=q  -> Retorna libros filtrados por 'q'
    // =================================================================
    @GetMapping
    public ResponseEntity<List<Libro>> listarOBuscar(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isEmpty()) {
            // Llama al servicio de búsqueda si se proporciona un keyword
            return ResponseEntity.ok(libroService.buscar(keyword));
        }
        // Llama al servicio de listar todos si no hay keyword
        return ResponseEntity.ok(libroService.listarTodos());
    }

    // =================================================================
    // MÉTODOS ANTERIORES (Mantenidos)
    // =================================================================

    // (ELIMINADO: Ya no es necesario el @GetMapping("/buscar") ya que fue fusionado)

    @GetMapping("/{id}")
    public ResponseEntity<Libro> buscarPorId(@PathVariable Long id) {
        return libroService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Libro> crear(@RequestBody Libro libro) {
        return ResponseEntity.ok(libroService.guardar(libro));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Libro> actualizar(@PathVariable Long id, @RequestBody Libro libro) {
        if (!libroService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        libro.setIdLibro(id);
        return ResponseEntity.ok(libroService.guardar(libro));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!libroService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/disponibles")
    public ResponseEntity<Long> contarDisponibles(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.contarDisponibles(id));
    }
}