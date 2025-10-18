package com.umg.Biblioteca_virtual.Controllers;

import com.umg.Biblioteca_virtual.entities.PoliticaPrestamo;
import com.umg.Biblioteca_virtual.services.PoliticaPrestamoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/politicas")
@CrossOrigin(origins = "*")
public class PoliticaPrestamoRestController {

    @Autowired
    private PoliticaPrestamoService politicaService;

    @GetMapping
    public ResponseEntity<List<PoliticaPrestamo>> listar() {
        return ResponseEntity.ok(politicaService.listarTodas());
    }

    @GetMapping("/activa")
    public ResponseEntity<PoliticaPrestamo> obtenerActiva() {
        return politicaService.obtenerActiva()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PoliticaPrestamo> buscarPorId(@PathVariable Long id) {
        return politicaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PoliticaPrestamo> crear(@RequestBody PoliticaPrestamo politica) {
        return ResponseEntity.ok(politicaService.guardar(politica));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PoliticaPrestamo> actualizar(@PathVariable Long id,
                                                       @RequestBody PoliticaPrestamo politica) {
        if (!politicaService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        politica.setIdPolitica(id);
        return ResponseEntity.ok(politicaService.guardar(politica));
    }

    @PostMapping("/{id}/activar")
    public ResponseEntity<?> activar(@PathVariable Long id) {
        try {
            PoliticaPrestamo politica = politicaService.activar(id);
            return ResponseEntity.ok(politica);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            politicaService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}