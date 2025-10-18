package com.umg.Biblioteca_virtual.Controllers;

import com.umg.Biblioteca_virtual.entities.Reserva;
import com.umg.Biblioteca_virtual.entities.Usuario;
import com.umg.Biblioteca_virtual.entities.Libro;
import com.umg.Biblioteca_virtual.services.ReservaService;
import com.umg.Biblioteca_virtual.Repositories.UsuarioRepository;
import com.umg.Biblioteca_virtual.Repositories.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LibroRepository libroRepository;

    /**
     * GET /api/reservas
     * Obtiene todas las reservas
     */
    @GetMapping("/reservas")
    public ResponseEntity<List<Reserva>> listarReservas() {
        try {
            List<Reserva> reservas = reservaService.listarTodas();
            return ResponseEntity.ok(reservas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/reservas/{id}
     * Obtiene una reserva por ID
     */
    @GetMapping("/reservas/{id}")
    public ResponseEntity<Reserva> obtenerReserva(@PathVariable Long id) {
        return reservaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/reservas/estado/{estado}
     * Obtiene reservas filtradas por estado
     */
    @GetMapping("/reservas/estado/{estado}")
    public ResponseEntity<List<Reserva>> listarPorEstado(@PathVariable String estado) {
        try {
            List<Reserva> reservas = reservaService.listarPorEstado(estado);
            return ResponseEntity.ok(reservas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * POST /api/reservas
     * Crea una nueva reserva
     */
    @PostMapping("/reservas")
    public ResponseEntity<?> crearReserva(@RequestBody Reserva reserva) {
        try {
            // Validar que el usuario existe
            Usuario usuario = usuarioRepository.findById(reserva.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Validar que el libro existe
            Libro libro = libroRepository.findById(reserva.getLibro().getIdLibro())
                    .orElseThrow(() -> new RuntimeException("Libro no encontrado"));

            reserva.setUsuario(usuario);
            reserva.setLibro(libro);

            Reserva nuevaReserva = reservaService.crear(reserva);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReserva);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error al crear la reserva"));
        }
    }

    /**
     * PUT /api/reservas/{id}/cumplir
     * Marca una reserva como cumplida
     */
    @PutMapping("/reservas/{id}/cumplir")
    public ResponseEntity<?> cumplirReserva(@PathVariable Long id) {
        try {
            Reserva reserva = reservaService.cumplir(id);
            return ResponseEntity.ok(reserva);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error al cumplir la reserva"));
        }
    }

    /**
     * PUT /api/reservas/{id}/cancelar
     * Cancela una reserva
     */
    @PutMapping("/reservas/{id}/cancelar")
    public ResponseEntity<?> cancelarReserva(@PathVariable Long id) {
        try {
            Reserva reserva = reservaService.cancelar(id);
            return ResponseEntity.ok(reserva);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error al cancelar la reserva"));
        }
    }

    /**
     * DELETE /api/reservas/{id}
     * Elimina una reserva por ID
     */
    @DeleteMapping("/reservas/{id}")
    public ResponseEntity<?> eliminarReserva(@PathVariable Long id) {
        try {
            reservaService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error al eliminar la reserva"));
        }
    }
}
