package com.umg.Biblioteca_virtual.Controllers;

import com.umg.Biblioteca_virtual.entities.Prestamo;
import com.umg.Biblioteca_virtual.services.PrestamoService;
import com.umg.Biblioteca_virtual.Repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prestamos")
@CrossOrigin(origins = "*")
public class PrestamoRestController {

    @Autowired
    private PrestamoService prestamoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping
    public ResponseEntity<List<Prestamo>> listar(
            @RequestParam(required = false) String busqueda, // **AÑADIDO: Recibir el parámetro de búsqueda**
            @RequestParam(required = false) String estado) {

        // 1. PRIORIZAR BÚSQUEDA GENERAL (por ID, usuario o libro)
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            // Llama al nuevo método del servicio para buscar
            return ResponseEntity.ok(prestamoService.buscarPorTermino(busqueda.trim()));
        }

        // 2. CAER EN FILTRO POR ESTADO (si no hay búsqueda)
        if (estado != null && !estado.isEmpty() && !"Todos los estados".equalsIgnoreCase(estado)) {
            return ResponseEntity.ok(prestamoService.listarPorEstado(estado));
        }

        // 3. DEVOLVER TODOS POR DEFECTO
        return ResponseEntity.ok(prestamoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prestamo> buscarPorId(@PathVariable Long id) {
        return prestamoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping // CREAR
    public ResponseEntity<?> crear(@RequestBody Prestamo prestamo) {
        try {
            Prestamo nuevoPrestamo = prestamoService.crear(prestamo);
            return ResponseEntity.ok(nuevoPrestamo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}") // ACTUALIZAR
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Prestamo prestamoDetails) {
        try {
            Prestamo prestamoActualizado = prestamoService.actualizar(id, prestamoDetails);
            return ResponseEntity.ok(prestamoActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}") // ELIMINAR
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        try {
            prestamoService.eliminar(id);
            return ResponseEntity.noContent().build(); // 204 No Content
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/devolver")
    public ResponseEntity<?> registrarDevolucion(@PathVariable Long id,
                                                 @RequestBody Map<String, String> body) {
        try {
            // Manejo de fecha de devolución enviada desde el frontend
            LocalDateTime fechaDevolucion = LocalDateTime.parse(body.get("fechaDevolucion"));
            Prestamo prestamo = prestamoService.registrarDevolucion(id, fechaDevolucion);
            return ResponseEntity.ok(prestamo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/vencidos")
    public ResponseEntity<List<Prestamo>> obtenerVencidos() {
        return ResponseEntity.ok(prestamoService.obtenerVencidos());
    }

    @GetMapping("/por-vencer")
    public ResponseEntity<List<Prestamo>> obtenerPorVencer(@RequestParam(defaultValue = "3") int dias) {
        return ResponseEntity.ok(prestamoService.obtenerPorVencer(dias));
    }

    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Long>> obtenerEstadisticas() {
        return ResponseEntity.ok(Map.of(
                "activos", prestamoService.contarPorEstado("activo"),
                "vencidos", prestamoService.obtenerVencidos().size() * 1L,
                "devueltos", prestamoService.contarPorEstado("devuelto")
        ));
    }
}