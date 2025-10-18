package com.umg.Biblioteca_virtual.Controllers;

import com.umg.Biblioteca_virtual.entities.Usuario;
import com.umg.Biblioteca_virtual.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api") // <--- CAMBIO CLAVE: Mapeo Base a /api
@CrossOrigin(origins = "*")
public class UsuarioRestController {

    @Autowired
    private UsuarioService usuarioService;

    // GET /api/usuarios: Usado por el frontend para llenar el select.
    @GetMapping("/usuarios") // <--- Incluir el recurso en el método
    public ResponseEntity<List<Usuario>> listar() {
        // El frontend solo necesita los usuarios activos (por defecto, la lista completa también funciona)
        // Si tienes un método listarActivos() en tu servicio, úsalo aquí.
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ... (rest of CRUD methods follow the pattern: @PostMapping("/usuarios"), etc.) ...
}